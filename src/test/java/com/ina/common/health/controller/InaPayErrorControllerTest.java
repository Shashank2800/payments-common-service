package com.ina.common.health.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import com.ina.common.CommonObjects;
import com.ina.common.constants.ApiEndpoints;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class InaPayErrorControllerTest extends CommonObjects {

	
	@InjectMocks
	InaPayErrorController inaPayErrorController;
	
	@Test
	void testHandleError() {
		String errorPage = inaPayErrorController.handleError();
		assertEquals("error-proxy", errorPage);
	}
	
	@Test
	void testHandleErrorProxyPage() {
		String errorPage = inaPayErrorController.handleErrorProxyPage();
		assertEquals(ApiEndpoints.API + ApiEndpoints.V1_ERROR, errorPage);
	}
	
}
