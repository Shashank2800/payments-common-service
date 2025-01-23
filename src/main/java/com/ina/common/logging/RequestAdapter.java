package com.ina.common.logging;

import java.io.IOException;
import java.lang.reflect.Type;

import com.ina.common.model.Request;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;

import com.google.gson.Gson;
import com.ina.common.constants.AppConstants;
import com.ina.common.model.ApiInContext;
import com.ina.common.model.CommonRequest;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ControllerAdvice
public class RequestAdapter implements RequestBodyAdvice {

    private final HttpServletRequest httpServletRequest;
    
    public RequestAdapter(HttpServletRequest httpServletRequest) {
    	this.httpServletRequest = httpServletRequest;
    	
    }

    @Override
    public boolean supports(MethodParameter methodParameter, Type targetType,
                            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    /**
     * The default implementation returns the body that was passed in.
     */
    @Override
    public Object afterBodyRead(Object body, HttpInputMessage inputMessage, MethodParameter parameter,
                                Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        MDC.clear();
        readAndSetApiInContext(body);
        MDC.put(AppConstants.MDC_API, httpServletRequest.getServletPath());
        log.info("Request from {} and API IN Payload: {}", httpServletRequest.getRequestURL(), new Gson().toJson(body));

        return body;
    }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, MethodParameter parameter, Type targetType,
                                           Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
        return inputMessage;
    }

    @Override
    public Object handleEmptyBody(Object body, HttpInputMessage inputMessage, MethodParameter parameter,
                                  Type targetType, Class<? extends HttpMessageConverter<?>> converterType) {
        return body;
    }

    private ApiInContext readAndSetApiInContext(Object body) {
        if(body instanceof CommonRequest){
            CommonRequest commonRequest = (CommonRequest) body;
            MDC.put(AppConstants.MDC_IN_REF_ID,
                    commonRequest.getApiInContext() == null ? "NOT-FOUND" : commonRequest.getApiInContext().getInputRefId());
            MDC.put(AppConstants.MDC_DEVICE_ID,
                    commonRequest.getDeviceMetadata() == null ? "NOT-FOUND" : commonRequest.getDeviceMetadata().getDeviceId());
            return commonRequest.getApiInContext();
        } else{
            Request request = (Request) body;
            MDC.put(AppConstants.MDC_IN_REF_ID,
                    request.getApiInContext() == null ? "NOT-FOUND" : request.getApiInContext().getInputRefId());
            return request.getApiInContext();
        }
    }

}
