package com.ina.common.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.jboss.logging.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Objects;

import static com.ina.common.constants.AppConstants.UN_AUTHORIZED;

@Component
@Slf4j
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    @Autowired
    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        String errorMessage = authException.getMessage() != null ? authException.getMessage() : UN_AUTHORIZED;
        ResponseEntity<CommonResponse> commonResponseResponseEntity= new ResponseEntity<>(CommonResponse.builder()
                .apiOutContext(ApiOutContext.builder()
                .outputRefId((String) MDC.get(AppConstants.MDC_IN_REF_ID))
                .code(AppErrorConstants.ERROR_INVALID_REQUEST)
                .message(errorMessage).build()).build(), HttpStatus.BAD_REQUEST);
        log.info("Access denied exception : {}", Objects.requireNonNull(commonResponseResponseEntity.getBody()).toString());
        response.getWriter().write(objectMapper.writeValueAsString(commonResponseResponseEntity.getBody()));
    }
}
