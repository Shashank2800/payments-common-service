package com.ina.common.exception.handler;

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

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final InaPayMessages messages;
    
    public GlobalExceptionHandler(InaPayMessages messages) {
    	this.messages = messages;
    }

    @ExceptionHandler(CommonValidationException.class)
    public ResponseEntity<CommonResponse> handleValidationException(CommonValidationException ex) {
        return new ResponseEntity<>(CommonResponse.builder().apiOutContext(buildApiOutContext(ex)).build(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<CommonResponse> handleValidationException(MethodArgumentNotValidException ex) {
        return new ResponseEntity<>(CommonResponse.builder()
                .apiOutContext(ApiOutContext.builder()
                        .outputRefId((String) MDC.get(AppConstants.MDC_IN_REF_ID))
                        .message(ex.getBindingResult()
                                .getAllErrors()
                                .get(0)
                                .getDefaultMessage())
                        .build())
                .build(), HttpStatus.BAD_REQUEST);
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
        return getBadRequestResponse();
    }

    private ApiOutContext buildApiOutContext(CommonValidationException ex) {
        return ApiOutContext.builder()
                .code(ex.getCode())
                .message(messages.get(ex.getCode()))
                .outputRefId(MDC.get(AppConstants.MDC_IN_REF_ID).toString())
                .build();
    }

    private ResponseEntity<CommonResponse> getBadRequestResponse() {
        return new ResponseEntity<>(CommonResponse.builder()
                .apiOutContext(ApiOutContext.builder()
                        .outputRefId((String) MDC.get(AppConstants.MDC_IN_REF_ID))
                        .code(AppErrorConstants.ERROR_INVALID_REQUEST)
                        .message(messages.get(AppErrorConstants.ERROR_INVALID_REQUEST))
                        .build())
                .build(), HttpStatus.BAD_REQUEST);
    }

}
