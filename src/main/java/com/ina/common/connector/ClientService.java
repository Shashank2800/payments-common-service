package com.ina.common.connector;

import java.util.Collections;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.ina.common.exception.PartnerResponseException;

import jakarta.annotation.Nonnull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
public class ClientService<T, R> {

    @Nonnull
    private HttpConnectionManager httpConnectionManager;

    @Nonnull
    private String targetUri;

    @Nonnull
    private String endpoint;

    private String targetIdentifier;

    private Map<String, String> headers;

    public R process(T request, Class<R> responseClass) {
        String fullURL = targetUri.concat(endpoint);
        log.info("Calling Target {} with URL: {} to perform process", targetIdentifier, fullURL);
        RestTemplate restTemplate = httpConnectionManager.createRestTemplate(targetIdentifier, targetUri);
        log.info("request body {} After exchange  : {} ", request, new HttpEntity<>(request, buildHttpHeaders()));
        ResponseEntity<R> response = restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(request, buildHttpHeaders()),
                responseClass);
        log.info("Api Response : {}",response);
        validateHttpResponse(response);
        return response.getBody();
    }

    /**
     * Method to call HTTP GET API Endpoints
     *
     * @param responseClass
     * @return
     */
    public R process(Class<R> responseClass) {
        String fullURL = targetUri.concat(endpoint);
        log.info("Calling Target {} with URL: {} ", targetIdentifier, fullURL);
        RestTemplate restTemplate = httpConnectionManager.createRestTemplate(targetIdentifier, targetUri);
        ResponseEntity<R> response = restTemplate.exchange(fullURL, HttpMethod.GET, new HttpEntity<>(buildHttpHeaders()),
                responseClass);
        log.info("Response : {}",response);
        validateHttpResponse(response);
        return response.getBody();
    }

    public R hostURLProcess(T request, Class<R> responseClass, String xApiKey) {
        String fullURL = targetUri.concat(endpoint);
        log.info("Calling host Target {} with URL: {} to perform process", targetIdentifier, fullURL);
        RestTemplate restTemplate = httpConnectionManager.createRestTemplate(targetIdentifier, targetUri);
        log.info("request host body {} After exchange  : {} ", request, new HttpEntity<>(request, buildHttpHeaders(xApiKey)));
        ResponseEntity<R> response = restTemplate.exchange(fullURL, HttpMethod.POST, new HttpEntity<>(request, buildHttpHeaders(xApiKey)),
                responseClass);
        log.info("host Api Response : {}",response);
        validateHttpResponse(response);
        return response.getBody();
    }

    private HttpHeaders buildHttpHeaders() {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }
        return httpHeaders;
    }


    private HttpHeaders buildHttpHeaders(String xApikey) {
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("x-api-key", xApikey);
        httpHeaders.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        if (headers != null) {
            headers.forEach(httpHeaders::set);
        }
        return httpHeaders;
    }

    private void validateHttpResponse(ResponseEntity<?> response) {
        if (response.getStatusCode().value() != HttpStatus.OK.value()) {
            throw new PartnerResponseException(targetUri, targetIdentifier, partnerMessage(response.getBody()));
        }
    }
    
    private String partnerMessage(Object response) {
    	if(null != response) {
    		return response.toString();
    	}
    	return null;
    }
}
