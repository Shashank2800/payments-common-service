package com.ina.common.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.jboss.logging.MDC;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.core.MethodParameter;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.validation.Validator;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.WebDataBinder;

import com.ina.common.config.HikariDataSource;
import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.exception.handler.GlobalExceptionHandler;
import com.ina.common.model.CommonRequest;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {
	
	@Mock
	private InaPayMessages inaPayMessages;
	
	@Resource
    private Validator validator;
	
	@Test
	void testGlobalExceptionHandlerHandleValidationExc() {
		GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(inaPayMessages);
		MDC.put(AppConstants.MDC_IN_REF_ID, UUID.randomUUID().toString());
		ResponseEntity<CommonResponse> responseEntity = exceptionHandler.handleValidationException(new CommonValidationException(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), AppErrorConstants.ERROR_BAD_REQUEST));
		assertEquals(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), responseEntity.getBody().getApiOutContext().getOutputRefId());
		responseEntity = exceptionHandler.handleValidationException(new CommonValidationException(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), AppErrorConstants.ERROR_BAD_REQUEST, new Throwable()));
		assertEquals(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), responseEntity.getBody().getApiOutContext().getOutputRefId());
		responseEntity = exceptionHandler.handleValidationException(new CommonValidationException(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), AppErrorConstants.ERROR_BAD_REQUEST, "Bad Request", new Throwable()));
		assertEquals(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), responseEntity.getBody().getApiOutContext().getOutputRefId());
		responseEntity = exceptionHandler.handleValidationException(new CommonValidationException(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), AppErrorConstants.ERROR_BAD_REQUEST, "Bad Request", "Test Case Executing", new Throwable()));
		assertEquals(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), responseEntity.getBody().getApiOutContext().getOutputRefId());
		
	}
	
	@Test
	void testGlobalExceptionHandlerMethodArgumentNotValidException() {
		GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(inaPayMessages);
		MDC.put(AppConstants.MDC_IN_REF_ID, UUID.randomUUID().toString());
		Map<String, String> map = HashMap.newHashMap(1);
		map.put("org.springframework.validation.BindingResult.getApiInContext", "getApiInContext");
		
		CommonRequest formObject = new CommonRequest();
        MockHttpServletRequest mockRequest = new MockHttpServletRequest("POST", "/todo/add");
		
		MethodParameter methodParameter = MethodParameter.forExecutable(HikariDataSource.class.getDeclaredConstructors()[0], -1);	
		
		ResponseEntity<CommonResponse> responseEntity = exceptionHandler.handleValidationException(new MethodArgumentNotValidException(methodParameter, bindAndValidate(mockRequest, formObject)));
		assertEquals(MDC.get(AppConstants.MDC_IN_REF_ID).toString(), responseEntity.getBody().getApiOutContext().getOutputRefId());
		
	}
	
	@Test
	void testGlobalExceptionHandlerHttpMediaTypeNotSupportedExc() {
		GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(inaPayMessages);
		MDC.put(AppConstants.MDC_IN_REF_ID, UUID.randomUUID().toString());
		ResponseEntity<CommonResponse> responseEntity = exceptionHandler.handleHttpMediaTypeNotSupportedException(new HttpMediaTypeNotSupportedException(AppErrorConstants.ERROR_BAD_REQUEST));
		assertNotNull(responseEntity);
	}
	
	@Test
	void testGlobalExceptionHandlerHttpRequestMethodNotSupportedExc() {
		GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(inaPayMessages);
		MDC.put(AppConstants.MDC_IN_REF_ID, UUID.randomUUID().toString());
		ResponseEntity<CommonResponse> responseEntity = exceptionHandler.handleHttpRequestMethodNotSupportedException(new HttpRequestMethodNotSupportedException(AppErrorConstants.ERROR_BAD_REQUEST));
		assertNotNull(responseEntity);
	}
	
	@Test
	void testGlobalExceptionHandlerHttpMessageNotReadableExc() {
		GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler(inaPayMessages);
		MDC.put(AppConstants.MDC_IN_REF_ID, UUID.randomUUID().toString());
		ResponseEntity<CommonResponse> responseEntity = exceptionHandler.handleHttpMessageNotReadableException(new HttpMessageNotReadableException(AppErrorConstants.ERROR_BAD_REQUEST, new MockHttpInputMessage(new String().getBytes())));
		assertNotNull(responseEntity);
	}
	
	private BindingResult bindAndValidate(HttpServletRequest request, Object formObject) {
        WebDataBinder binder = new WebDataBinder(formObject);
        binder.setValidator(validator);
        binder.bind(new MutablePropertyValues(request.getParameterMap()));
        binder.getBindingResult().addError(new ObjectError("test", "Error"));
        return binder.getBindingResult();
    }
	
	@Test
	void testPartnerResponseException() {
		PartnerResponseException pRE = new PartnerResponseException("test", "Error");
		assertNotNull(pRE);
		assertEquals("test", pRE.getCode());
		assertEquals("Error", pRE.getMessage());
		assertNull(pRE.getAddMessage());
		pRE = new PartnerResponseException("test", "Error", "addError");
		assertEquals("test", pRE.getCode());
		assertEquals("Error", pRE.getMessage());
		assertEquals("addError", pRE.getAddMessage());
	}

}
