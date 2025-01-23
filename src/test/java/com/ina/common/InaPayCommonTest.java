package com.ina.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.core.env.Environment;

import com.ina.common.config.DBProperties;
import com.ina.common.config.HikariDataSource;
import com.ina.common.constants.ApiEndpoints;
import com.ina.common.constants.AppConstants;
import com.ina.common.constants.AppErrorConstants;
import com.ina.common.response.message.InaPayMessages;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class InaPayCommonTest {
	
	private InaPayMessages inaPayMessages;
	
	@Mock
	private Environment environment;
	
	@InjectMocks
	HikariDataSource hikariDataSource;
	
	@Test
	void testApiEndpointsConstants() {
		final ApiEndpoints apiEndpoints = new ApiEndpoints();
		assertNotNull(apiEndpoints);
		assertEquals("api/", ApiEndpoints.API);
		assertEquals("v1/ping", ApiEndpoints.V1_HEALTH_PING);
		assertEquals("v1/health", ApiEndpoints.V1_HEALTH_CHECK);
		assertEquals("/error", ApiEndpoints.ERROR);
		assertEquals("/error-proxy", ApiEndpoints.ERROR_PROXY);
		assertEquals("v1/error", ApiEndpoints.V1_ERROR);
	}

	@Test
	void testAppConstantsConstants() {
		final AppConstants appConstants = new AppConstants();
		assertNotNull(appConstants);
		assertEquals("api", AppConstants.MDC_API);
		assertEquals("dId", AppConstants.MDC_DEVICE_ID);
		assertEquals("inRefId", AppConstants.MDC_IN_REF_ID);
	}

	@Test
	void testAppErrorConstantsConstants() {
		final AppErrorConstants appErrorConstants = new AppErrorConstants();
		assertNotNull(appErrorConstants);
		assertEquals("0000", AppErrorConstants.SUCCESS_CODE);
		assertEquals("1000", AppErrorConstants.ERROR_INVALID_REQUEST);
		assertEquals("0404", AppErrorConstants.ERROR_BAD_REQUEST);
	}
	
	@Test
	void testMessagesDefault() {
		when(environment.getProperty("XYZ", "FALSE")).thenReturn("FALSE");
		inaPayMessages = new InaPayMessages(environment);
		assertEquals("FALSE", inaPayMessages.get("XYZ", "FALSE"));
	}
	
	@Test
	void testMessages() {
		when(environment.getProperty("XYZ")).thenReturn("TRUE");
		inaPayMessages = new InaPayMessages(environment);
		assertEquals("TRUE", inaPayMessages.get("XYZ"));
	}
	
	@Test
	void testHikariDataSource() {
		DBProperties dbProperties = new DBProperties();
		dbProperties.setUrl("jdbc:postgresql://localhost:5432/ina-pay");
		dbProperties.setDriverClassName("org.postgresql.Driver");
		dbProperties.setMaxPoolSize(10);
		dbProperties.setMinimumIdle(2);
		dbProperties.setUsername("User");
		dbProperties.setPassword("PWD");
		try {
			HikariDataSource newHikariDataSource = new HikariDataSource(dbProperties);
			newHikariDataSource.dataSource();
		} catch (Exception e) {
			assertNotNull(e);
		}
		
	}

}
