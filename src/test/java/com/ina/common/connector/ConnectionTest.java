package com.ina.common.connector;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ina.common.CommonObjects;
import com.ina.common.exception.PartnerResponseException;
import com.ina.common.model.ApiOutContext;
import com.ina.common.model.CommonRequest;
import com.ina.common.model.CommonResponse;

@AutoConfigureMockMvc
@ExtendWith(MockitoExtension.class)
class ConnectionTest extends CommonObjects {
	
	@Mock
	HttpConnectionManager connectionManager;
	
	ClientService<CommonRequest, CommonResponse> clientService;
	
	@Mock
	RestTemplate restTemplate;
	
	Map<String, String> headerMap = HashMap.newHashMap(1);
	HttpHeaders httpHeaders;
	
	@BeforeEach
	void setup() {

        httpHeaders = new HttpHeaders();
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headerMap.put("token", "XYZ");
        headerMap.forEach(httpHeaders::set);
	}

	@Test
	void testHttpConnectionManager() {
		HttpConnectionManager newConnectionManager = new HttpConnectionManager(new ObjectMapper());
		RestTemplate newRestTemplate =  newConnectionManager.createRestTemplate("test", "http://localhost/");
		assertNotNull(newRestTemplate);
		newRestTemplate =  newConnectionManager.createRestTemplate("test", "http://localhost/");
		assertNotNull(newRestTemplate);
	}
	
	@Test
	void testClientService() {
		
		clientService = new ClientService<CommonRequest, CommonResponse>(
				connectionManager, "http://localhost:8811/ip-pg-connector", "/api/v1/health", "P1", headerMap);
		
		String fullURL = "http://localhost:8811/ip-pg-connector".concat("/api/v1/health");
		CommonRequest commonRequest = new CommonRequest();
		when(connectionManager.createRestTemplate("P1", "http://localhost:8811/ip-pg-connector")).thenReturn(restTemplate);
		CommonResponse commonResponse = new CommonResponse();
		ApiOutContext apiOutContext = new ApiOutContext();
		apiOutContext.setOutputRefId(UUID.randomUUID().toString());
		commonResponse.setApiOutContext(apiOutContext);
		ResponseEntity<CommonResponse> responseEntity = new ResponseEntity<CommonResponse>(commonResponse, HttpStatusCode.valueOf(200));
		when(restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(commonRequest, httpHeaders),
                CommonResponse.class)).thenReturn(responseEntity);
		
		CommonResponse mhResponse = clientService.process(commonRequest, CommonResponse.class);
		
		assertNotNull(mhResponse);
	}
	
	@Test
	void testClientServiceNullHeaders() {
		
		clientService = new ClientService<CommonRequest, CommonResponse>(
				connectionManager, "http://localhost:8811/ip-pg-connector", "/api/v1/health", "P1", null);
		
		String fullURL = "http://localhost:8811/ip-pg-connector".concat("/api/v1/health");
		CommonRequest commonRequest = new CommonRequest();
		when(connectionManager.createRestTemplate("P1", "http://localhost:8811/ip-pg-connector")).thenReturn(restTemplate);
		CommonResponse commonResponse = new CommonResponse();
		ApiOutContext apiOutContext = new ApiOutContext();
		apiOutContext.setOutputRefId(UUID.randomUUID().toString());
		commonResponse.setApiOutContext(apiOutContext);
		ResponseEntity<CommonResponse> responseEntity = new ResponseEntity<CommonResponse>(commonResponse, HttpStatusCode.valueOf(200));
		
		when(restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(commonRequest, getHttpHeaders()),
                CommonResponse.class)).thenReturn(responseEntity);
		
		CommonResponse mhResponse = clientService.process(commonRequest, CommonResponse.class);
		
		assertNotNull(mhResponse);
	}
	
	@Test
	void testClientServiceNotOK() {
		
		clientService = new ClientService<CommonRequest, CommonResponse>(
				connectionManager, "http://localhost:8811/ip-pg-connector", "/api/v1/health", "P1", null);
		
		String fullURL = "http://localhost:8811/ip-pg-connector".concat("/api/v1/health");
		CommonRequest commonRequest = new CommonRequest();
		when(connectionManager.createRestTemplate("P1", "http://localhost:8811/ip-pg-connector")).thenReturn(restTemplate);
		CommonResponse commonResponse = new CommonResponse();
		ApiOutContext apiOutContext = new ApiOutContext();
		apiOutContext.setOutputRefId(UUID.randomUUID().toString());
		commonResponse.setApiOutContext(apiOutContext);
		ResponseEntity<CommonResponse> responseEntity = new ResponseEntity<CommonResponse>(commonResponse, HttpStatusCode.valueOf(400));
		
		when(restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(commonRequest, getHttpHeaders()),
                CommonResponse.class)).thenReturn(responseEntity);
		
		try {
			clientService.process(commonRequest, CommonResponse.class);
			
		} catch (PartnerResponseException e) {
			assertNotNull(e);
		}
	}
	
	@Test
	void testClientServiceResponseNull() {
		
		clientService = new ClientService<CommonRequest, CommonResponse>(
				connectionManager, "http://localhost:8811/ip-pg-connector", "/api/v1/health", "P1", null);
		
		String fullURL = "http://localhost:8811/ip-pg-connector".concat("/api/v1/health");
		CommonRequest commonRequest = new CommonRequest();
		when(connectionManager.createRestTemplate("P1", "http://localhost:8811/ip-pg-connector")).thenReturn(restTemplate);
		CommonResponse commonResponse=null;
		ResponseEntity<CommonResponse> responseEntity = new ResponseEntity<CommonResponse>(commonResponse, HttpStatusCode.valueOf(400));
		
		when(restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(commonRequest, getHttpHeaders()),
                CommonResponse.class)).thenReturn(responseEntity);
		
		try {
			clientService.process(commonRequest, CommonResponse.class);
			
		} catch (PartnerResponseException e) {
			assertNotNull(e);
		}
	}
	
	private HttpHeaders getHttpHeaders() {
		HttpHeaders newHttpHeaders = new HttpHeaders();
		newHttpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
		return newHttpHeaders;
	}

}
