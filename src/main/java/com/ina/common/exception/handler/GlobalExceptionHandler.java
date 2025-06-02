package com.ina.common.exception.handler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.ina.common.exception.IPISOException;
import org.jboss.logging.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.exception.CommonValidationException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;

import java.util.Arrays;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final InaPayMessages messages;
    
    public GlobalExceptionHandler(InaPayMessages messages) {
    	this.messages = messages;
    }

    @ExceptionHandler(CommonValidationException.class)
    public ResponseEntity<CommonResponse> handleValidationException(CommonValidationException ex) {
        CommonResponse commonResponse = new CommonResponse();
        commonResponse.setApiOutContext(buildApiOutContext(ex));
        return new ResponseEntity<>(commonResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> handleValidationException(MethodArgumentNotValidException ex) {
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(MDC.get(AppConstants.MDC_IN_REF_ID).toString());
        apiOutContext.setMessage(ex.getBindingResult().getAllErrors().get(0).getDefaultMessage());
        commonResponse.setApiOutContext(apiOutContext);
        return new ResponseEntity<>(commonResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<CommonResponse> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException ex) {
        return getBadRequestResponse();
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<CommonResponse> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        return getBadRequestResponse();
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<CommonResponse> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();

        if (cause instanceof InvalidFormatException ife && ife.getTargetType().isEnum()) {
            String invalidValue = String.valueOf(ife.getValue());
            Class<?> enumClass = ife.getTargetType();
            String allowedValues = Arrays.toString(enumClass.getEnumConstants());

            String message = String.format(
                    "Invalid value '%s' for enum '%s'. Allowed values are: %s",
                    invalidValue, enumClass.getSimpleName(), allowedValues
            );

            CommonResponse commonResponse = new CommonResponse();
            ApiOutContext apiOutContext = new ApiOutContext();
            apiOutContext.setOutputRefId("1234567890");
            apiOutContext.setMessage(message);
            apiOutContext.setCode("1000");
            commonResponse.setApiOutContext(apiOutContext);
            return new ResponseEntity<>(commonResponse, HttpStatus.BAD_REQUEST);
        }
        return getBadRequestResponse();
    }

    private ApiOutContext buildApiOutContext(CommonValidationException ex) {
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(MDC.get(AppConstants.MDC_IN_REF_ID).toString());
        apiOutContext.setCode(ex.getCode());
        apiOutContext.setMessage(messages.get(ex.getCode()));
        return apiOutContext;
    }

    private ResponseEntity<CommonResponse> getBadRequestResponse() {
        CommonResponse commonResponse = new CommonResponse();
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(MDC.get(AppConstants.MDC_IN_REF_ID).toString());
        apiOutContext.setMessage(messages.get(AppErrorConstants.ERROR_INVALID_REQUEST));
        apiOutContext.setCode(AppErrorConstants.ERROR_INVALID_REQUEST);
        commonResponse.setApiOutContext(apiOutContext);
        return new ResponseEntity<>(commonResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(IPISOException.class)
    public ResponseEntity<CommonResponse> handleIPISOException(IPISOException ex) {
        CommonResponse commonResponse = new CommonResponse();
        commonResponse.setApiOutContext(buildApiOutContext(ex));
        return new ResponseEntity<>(commonResponse, HttpStatus.BAD_REQUEST);
    }

    private ApiOutContext buildApiOutContext(IPISOException ex) {
        ApiOutContext apiOutContext = new ApiOutContext();
        apiOutContext.setOutputRefId(ex.getInputRefId());
        apiOutContext.setCode(ex.getCode());
        apiOutContext.setMessage(messages.get(ex.getCode()));
        apiOutContext.setAddMessage(ex.getAddMessage());
        return apiOutContext;
    }

}
