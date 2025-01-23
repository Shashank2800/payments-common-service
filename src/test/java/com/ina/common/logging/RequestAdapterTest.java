package com.ina.common.logging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpInputMessage;
import org.springframework.mock.http.MockHttpInputMessage;

import com.ina.common.CommonObjects;
import com.ina.common.model.CommonRequest;

import jakarta.servlet.http.HttpServletRequest;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class RequestAdapterTest extends CommonObjects {

	@Mock
	HttpServletRequest httpServletRequest;
	
	@Mock
	MockHttpInputMessage httpInputMessage;
	
	@Test
	void testRequestAdapterAfterBodyRead() {
		RequestAdapter requestAdapter = new RequestAdapter(httpServletRequest);
		CommonRequest commonRequest = new CommonRequest();
		commonRequest.setApiInContext(buildApiInContext());
		commonRequest.setDeviceMetadata(buildDeviceMetadata());
		CommonRequest returnReq = (CommonRequest) requestAdapter.afterBodyRead(commonRequest, null, null, getClass(), null);
		assertNotNull(returnReq);
		assertEquals(commonRequest.getApiInContext().getInputRefId(), returnReq.getApiInContext().getInputRefId());
	}
	
	@Test
	void testRequestAdapterBeforeBodyRead() throws IOException {
		RequestAdapter requestAdapter = new RequestAdapter(httpServletRequest);
		HttpInputMessage retHttpInputMessage =  requestAdapter.beforeBodyRead(httpInputMessage, null, getClass(), null);
		assertNotNull(retHttpInputMessage);
	}
	
	@Test
	void testRequestAdapterHandleEmptyBody() {
		RequestAdapter requestAdapter = new RequestAdapter(httpServletRequest);
		Object obj =  requestAdapter.handleEmptyBody(null, httpInputMessage, null, getClass(), null);
		assertNull(obj);
	}
	
	@Test
	void testRequestAdapterSupport() {
		RequestAdapter requestAdapter = new RequestAdapter(httpServletRequest);
		boolean isSupported =  requestAdapter.supports(null, getClass(), null);
		assertTrue(isSupported);
	}
	
	
	@Test
	void testRequestAdapterNullRequest() {
		RequestAdapter requestAdapter = new RequestAdapter(httpServletRequest);
		CommonRequest commonRequest = new CommonRequest();
		CommonRequest returnReq = (CommonRequest) requestAdapter.afterBodyRead(commonRequest, null, null, getClass(), null);
		assertNotNull(returnReq);
	}
}
