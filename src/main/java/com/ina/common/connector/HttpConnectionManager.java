package com.ina.common.connector;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.hc.client5.http.classic.HttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class HttpConnectionManager {

    @Value("${ina.http.max-total:100}")
    private int httpMaxTotal;

    @Value("${ina.http.max-route:100}")
    private int httpMaxRoute;

    @Value("${ina.http.conn-timeout:3000}")
    private int httpConnTimeout;

    @Value("${ina.http.read-timeout:3000}")
    private int httpReadTimeout;

    private final ObjectMapper objectMapper;

    private static final Map<String, RestTemplate> connectionRestTemplatesMap = new ConcurrentHashMap<>(5);

    public HttpConnectionManager(ObjectMapper objectMapper) {
    	this.objectMapper = objectMapper;
    }
    
    public RestTemplate createRestTemplate(String partnerId, String rootUri) {

        if (connectionRestTemplatesMap.containsKey(partnerId)) {
            return connectionRestTemplatesMap.get(partnerId);
        } else {

            MappingJackson2HttpMessageConverter httpMsgConverter = new MappingJackson2HttpMessageConverter();
            httpMsgConverter.setObjectMapper(objectMapper);

			RestTemplate restTemplate = new RestTemplateBuilder().requestFactory(this::getHttpRequestFactory)
                    .rootUri(rootUri).connectTimeout(Duration.ofMillis(httpConnTimeout))
                    .readTimeout(Duration.ofMillis(httpReadTimeout))
                    .messageConverters(httpMsgConverter, new StringHttpMessageConverter()).build();
            connectionRestTemplatesMap.put(partnerId, restTemplate);
            return restTemplate;
        }
    }

    private HttpComponentsClientHttpRequestFactory getHttpRequestFactory() {
        PoolingHttpClientConnectionManager poolingHttpClientConnectionManager = PoolingHttpClientConnectionManagerBuilder
                .create().setMaxConnPerRoute(httpMaxRoute).setMaxConnTotal(httpMaxTotal).build();

        HttpClient httpClient = HttpClientBuilder.create().setConnectionManager(poolingHttpClientConnectionManager)
                .build();

        return new HttpComponentsClientHttpRequestFactory(httpClient);
    }
}
