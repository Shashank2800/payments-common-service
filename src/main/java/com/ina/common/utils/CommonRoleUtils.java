package com.ina.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.exception.JwtValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.model.Keys;
import com.ina.common.model.ResponseWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.*;
import java.util.stream.Collectors;

import static com.ina.common.constants.AppConstants.*;

@Component
@Slf4j
public class CommonRoleUtils {

    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * this method will validate and extract roles to GrantedAuthority
     *
     * @param keycloakAuthIssuer keycloakAuthIssuer
     * @param keycloakCertsUrl   keycloakCertsUrl
     * @param clientName         clientName
     * @return it returns jwtAuthenticationConverter to spring security
     */
    public static JwtAuthenticationConverter getJwtAuthenticationConverterHandler(String keycloakAuthIssuer, String keycloakCertsUrl, String clientName) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            CommonRoleUtils.validateJwt(jwt.getTokenValue(), keycloakAuthIssuer, keycloakCertsUrl);
            return CommonRoleUtils.extractRolesFromJwt(jwt, clientName);
        });
        return converter;
    }

    /**
     * validate the token using issuer and certs
     *
     * @param token              token
     * @param keycloakAuthIssuer keycloakAuthIssuer
     * @param keycloakCertsUrl   keycloakCertsUrl
     */
    public static void validateJwt(String token, String keycloakAuthIssuer, String keycloakCertsUrl) {
        log.info("Started validating JWT token");
        try {
            RSAPublicKey publicKey = getPublicKey(keycloakCertsUrl);
            JWTVerifier verifier = JWT.require(Algorithm.RSA256(publicKey, null))
                    .withIssuer(keycloakAuthIssuer)
                    .build();
            verifier.verify(token);
            log.info("JWT token validation completed successfully");
        } catch (JWTVerificationException exception) {
            throw new JwtValidationException(exception.getMessage(), HttpStatus.UNAUTHORIZED.value());
        }
    }

    /**
     * using certs will fetch public key to verify signature and claims
     *
     * @param keycloakCertsUrl keycloakCertsUrl
     * @return it returns RsaPublicKey
     */
    public static RSAPublicKey getPublicKey(String keycloakCertsUrl) {
        RestTemplate restTemplate = new RestTemplate();
        String url = UriComponentsBuilder.fromUriString(keycloakCertsUrl)
                .toUriString();
        ResponseEntity<ResponseWrapper> responseEntity = restTemplate.exchange(
                url,
                HttpMethod.GET,
                null, ResponseWrapper.class);
        List<Keys> keysList = Objects.requireNonNull(responseEntity.getBody()).getKeys();
        assert keysList != null;
        Optional<Keys> key = keysList.stream().filter(alg -> alg.getAlg().equals(RS_256)).findFirst();
        if (key.isPresent()) {
            String modulus = key.get().getN();
            String exponent = key.get().getE();
            BigInteger modulusBigInt = new BigInteger(1, Base64.getUrlDecoder().decode(modulus));
            BigInteger exponentBigInt = new BigInteger(1, Base64.getUrlDecoder().decode(exponent));

            try {
                RSAPublicKeySpec publicKeySpec = new RSAPublicKeySpec(modulusBigInt, exponentBigInt);
                KeyFactory keyFactory = KeyFactory.getInstance(RSA);
                return (RSAPublicKey) keyFactory.generatePublic(publicKeySpec);
            } catch (Exception e) {
                throw new JwtValidationException(e.getMessage(), HttpStatus.UNAUTHORIZED.value());
            }
        } else {
            throw new JwtValidationException("Invalid Token or Public Key", HttpStatus.UNAUTHORIZED.value());
        }
    }

    /**
     * Extract roles from the JWT token for a specific client ID and convert them to GrantedAuthority.
     *
     * @param jwt      The JWT token containing claims.
     * @param clientId The client ID for which roles are to be extracted.
     * @return A collection of GrantedAuthority containing roles for the specified client.
     */
    public static Collection<GrantedAuthority> extractRolesFromJwt(Jwt jwt, String clientId) {
        log.info("Extracting roles to Granted Authority");
        Map<String, Object> resourceAccess = jwt.getClaim(RESOURCE_ACCESS);

        if (resourceAccess == null || !resourceAccess.containsKey(clientId)) {
            return Collections.emptyList();
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> clientRoleMap = (Map<String, Object>) resourceAccess.get(clientId);

        @SuppressWarnings("unchecked")
        List<String> clientRoles = (List<String>) clientRoleMap.getOrDefault(ROLES, Collections.emptyList());
        log.info("Roles Extracted successfully");
        return clientRoles.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
    }

    /**
     * If a user doesn't have permission to access a specific API, throw an error such as "Access Denied."
     *
     * @return AccessDeniedHandler accessDeniedHandler
     */
    public static AccessDeniedHandler jwtAccessDeniedException() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            ResponseEntity<CommonResponse> commonResponseResponseEntity= new ResponseEntity<>(CommonResponse.builder()
                    .apiOutContext(ApiOutContext.builder()
                            .outputRefId((String) MDC.get(AppConstants.MDC_IN_REF_ID))
                            .code(AppErrorConstants.ERROR_INVALID_REQUEST)
                            .message(accessDeniedException.getMessage()).build()).build(), HttpStatus.FORBIDDEN);
            log.info("Access denied exception : {}", Objects.requireNonNull(commonResponseResponseEntity.getBody()).toString());
            response.getWriter().write(mapper.writeValueAsString(commonResponseResponseEntity.getBody()));
        };
    }
}
