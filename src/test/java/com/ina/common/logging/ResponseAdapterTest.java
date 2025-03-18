package com.ina.common.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.jboss.logging.MDC;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.http.MockHttpInputMessage;

import com.ina.common.CommonObjects;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonResponse;

import jakarta.servlet.http.HttpServletRequest;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class ResponseAdapterTest extends CommonObjects {

	@Mock
	HttpServletRequest httpServletRequest;
	
	@Mock
	MockHttpInputMessage httpInputMessage;
	
	
	@Test
	void testResponseAdapterBeforeBodyRead() {
		ResponseAdapter responseAdapter = new ResponseAdapter();
		CommonResponse commonResponse = new CommonResponse();
		ApiOutContext apiOutContext = new ApiOutContext();
		commonResponse.setApiOutContext(apiOutContext);
		CommonResponse returnRes = (CommonResponse) responseAdapter.beforeBodyWrite(commonResponse, null, null, null, null, null);
		assertNotNull(returnRes);
		assertEquals(0, MDC.getMap().size());
	}
	
	@Test
	void testResponseAdapterSupport() {
		ResponseAdapter responseAdapter = new ResponseAdapter();
		CommonResponse commonResponse = new CommonResponse();
		ApiOutContext apiOutContext = new ApiOutContext();
		commonResponse.setApiOutContext(apiOutContext);
		boolean returnRes = responseAdapter.supports(null, null);
		assertTrue(returnRes);
	}
}
