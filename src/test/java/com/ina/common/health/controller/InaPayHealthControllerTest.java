package com.ina.common.health.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import com.ina.common.CommonObjects;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.dao.CommonEntityTestRepository;
import com.ina.common.dao.entity.CommonEntityTest;
import com.ina.common.health.service.HealthService;
import com.ina.common.model.CommonRequest;
import com.ina.common.model.CommonResponse;
import com.ina.common.response.message.InaPayMessages;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class InaPayHealthControllerTest extends CommonObjects {
	
	@Mock
	private InaPayMessages inaPayMessages;

	@InjectMocks
    private HealthService healthService;
    
    private InaPayHealthController inaPayHealthController;
    
    @Mock
    CommonEntityTestRepository commonEntityTestRepository;
    
    @BeforeEach
	void contextLoads() {
		inaPayHealthController = new InaPayHealthController(inaPayMessages, healthService);
				
	}
	
	@Test
	void testPingApi() {
		assertNotNull(inaPayHealthController);
		CommonRequest request = new CommonRequest();
		request.setApiInContext(buildApiInContext());
		request.setDeviceMetadata(buildDeviceMetadata());
		CommonResponse commonResponse = inaPayHealthController.ping(request);
		assertNotNull(commonResponse);
		assertEquals(request.getApiInContext().getInputRefId(), commonResponse.getApiOutContext().getOutputRefId());
	}
	
	@Test
	void testHealthApi() {
		assertNotNull(inaPayHealthController);
		CommonRequest request = new CommonRequest();
		request.setApiInContext(buildApiInContext());
		request.setDeviceMetadata(buildDeviceMetadata());
		when(commonEntityTestRepository.findById(1)).thenReturn(Optional.of(new CommonEntityTest(1)));
		CommonResponse commonResponse = inaPayHealthController.health(request);
		assertNotNull(commonResponse);
		assertEquals(request.getApiInContext().getInputRefId(), commonResponse.getApiOutContext().getOutputRefId());
	}
	
	@Test
	void testHealthApiDBNotconnected() {
		assertNotNull(inaPayHealthController);
		CommonRequest request = new CommonRequest();
		request.setApiInContext(buildApiInContext());
		request.setDeviceMetadata(buildDeviceMetadata());
		CommonResponse commonResponse = inaPayHealthController.health(request);
		assertNotNull(commonResponse);
		assertEquals(request.getApiInContext().getInputRefId(), commonResponse.getApiOutContext().getOutputRefId());
	}
	
	@Test
	void testHandleErrorPage() {
		assertNotNull(inaPayHealthController);
		CommonResponse commonResponse = inaPayHealthController.handleErrorPage();
		assertNotNull(commonResponse);
		assertEquals(AppErrorConstants.ERROR_BAD_REQUEST, commonResponse.getApiOutContext().getCode());
	}
}
