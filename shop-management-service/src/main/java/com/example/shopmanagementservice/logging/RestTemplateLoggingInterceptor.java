package com.example.shopmanagementservice.logging;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class RestTemplateLoggingInterceptor implements ClientHttpRequestInterceptor {

    private static final String SERVICE_NAME = "SHOP-MS";

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        ClientHttpResponse response = execution.execute(request, body);
        String responseBody = new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8);

        log.info("""
                [OUTGOING REQUEST]
                Service: {}
                Target URL: {}
                Headers: {}
                Body: {}
                Response Body: {}
                """,
                SERVICE_NAME,
                request.getURI(),
                request.getHeaders(),
                new String(body, StandardCharsets.UTF_8),
                responseBody);

        return response;
    }

    public static RestTemplate bufferingRestTemplate(RestTemplate restTemplate) {
        ClientHttpRequestFactory factory = new BufferingClientHttpRequestFactory(new SimpleClientHttpRequestFactory());
        restTemplate.setRequestFactory(factory);
        return restTemplate;
    }
}
