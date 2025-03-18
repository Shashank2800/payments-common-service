package com.ina.common.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.JWTVerifier;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.connector.ClientService;
import com.ina.common.connector.HttpConnectionManager;
import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.exception.JwtValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.model.Keys;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.ECKey;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jwt.JWTParser;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.security.interfaces.ECPublicKey;
import java.text.ParseException;
import java.util.*;
import java.util.stream.Collectors;

import static com.ina.common.constants.AppConstants.*;

@Component
@Slf4j
public class CommonRoleUtils {

    ObjectMapper mapper = new ObjectMapper();

    HttpConnectionManager httpConnectionManager;

    @Autowired
    public CommonRoleUtils(HttpConnectionManager httpConnectionManager) {
        this.httpConnectionManager = httpConnectionManager;
    }

    /**
     * this method will validate and extract roles to GrantedAuthority
     *
     * @param keycloakAuthIssuer keycloakAuthIssuer
     * @param keycloakCertsUrl   keycloakCertsUrl
     * @param clientName         clientName
     * @return it returns jwtAuthenticationConverter to spring security
     */
    public JwtAuthenticationConverter getJwtAuthenticationConverterHandler(String keycloakAuthIssuer, String keycloakCertsUrl, String clientName) {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            validateJwt(jwt.getTokenValue(), keycloakAuthIssuer, keycloakCertsUrl);
            return extractRolesFromJwt(jwt, clientName);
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
    public void validateJwt(String token, String keycloakAuthIssuer, String keycloakCertsUrl) {
        log.info("Started validating JWT token");
        try {
            ECPublicKey publicKey = getPublicKey(keycloakCertsUrl, token);
            JWTVerifier verifier = JWT.require(Algorithm.ECDSA512(publicKey))
                    .withIssuer(keycloakAuthIssuer)
                    .build();
            verifier.verify(token);
            log.info("JWT token validation completed successfully");
        } catch (JWTVerificationException | JsonProcessingException | ParseException | JOSEException exception) {
            throw new JwtValidationException(exception.getMessage(), HttpStatus.UNAUTHORIZED.value());
        }
    }

    /**
     * using certs will fetch public key to verify signature and claims
     *
     * @param keycloakCertsUrl keycloakCertsUrl
     * @return it returns RsaPublicKey
     */
    public ECPublicKey getPublicKey(String keycloakCertsUrl, String jwtToken) throws JsonProcessingException, ParseException, JOSEException {
        com.nimbusds.jwt.JWT jwt = JWTParser.parse(jwtToken);
        String kid = jwt.getHeader().toJSONObject().get(KID).toString();
        String url = UriComponentsBuilder.fromUriString(keycloakCertsUrl)
                .toUriString();
        Keys key = callApiToFetchPublicKeys(url, kid);
        if (key != null) {
            JWK publicKey = JWK.parse(mapper.writeValueAsString(key));
            ECKey ecKey = (ECKey) publicKey;
            return ecKey.toECPublicKey();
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
    public Collection<GrantedAuthority> extractRolesFromJwt(Jwt jwt, String clientId) {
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
    public AccessDeniedHandler jwtAccessDeniedException() {
        return (request, response, accessDeniedException) -> {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            ResponseEntity<CommonResponse> commonResponseResponseEntity = getCommonResponseResponseEntity(accessDeniedException);
            log.info("Access denied exception : {}", Objects.requireNonNull(commonResponseResponseEntity.getBody()));
            response.getWriter().write(mapper.writeValueAsString(commonResponseResponseEntity.getBody()));
        };
    }

    private ResponseEntity<CommonResponse> getCommonResponseResponseEntity(AccessDeniedException accessDeniedException) {
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId((String) MDC.get(AppConstants.MDC_IN_REF_ID));
        apiOutContext.setMessage(accessDeniedException.getMessage());
        apiOutContext.setCode(AppErrorConstants.ERROR_INVALID_REQUEST);
        commonResponse.setApiOutContext(apiOutContext);
        return new ResponseEntity<>(commonResponse, HttpStatus.FORBIDDEN);
    }

    public Keys callApiToFetchPublicKeys(String baseURl, String kid) {

        ClientService<Object, Map> clientService = new ClientService<>(
                httpConnectionManager, baseURl, "", "v1", null);
        log.info("fetch public key");
        Map<String, Object> mapResponse = (Map<String, Object>) clientService.process(Map.class);
        List<Map<String, Object>> keysList = (List<Map<String, Object>>) mapResponse.get(AppConstants.KEYS);
        Optional<Keys> matchingKey = keysList.stream()
                .map(keyData -> {
                    String keyKid = (String) keyData.get(KID);
                    String kty = (String) keyData.get(KTY);
                    String alg = (String) keyData.get(ALG);
                    String use = (String) keyData.get(USE);
                    String crv = (String) keyData.get(CRV);
                    String x = (String) keyData.get(X);
                    String y = (String) keyData.get(Y);

                    return Keys.builder()
                            .kid(keyKid)
                            .kty(kty)
                            .alg(alg)
                            .use(use)
                            .crv(crv)
                            .x(x)
                            .y(y)
                            .build();
                })
                .filter(key -> key.getKid().equals(kid))
                .findFirst();
        return matchingKey.orElse(null);
    }

}
