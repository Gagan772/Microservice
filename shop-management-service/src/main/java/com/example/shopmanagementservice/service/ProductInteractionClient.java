package com.example.shopmanagementservice.service;

import com.example.shopmanagementservice.dto.ServiceInteractionRequest;
import com.example.shopmanagementservice.dto.ServiceInteractionResponse;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductInteractionClient {

    private final RestTemplate restTemplate;

    @Value("${product.service.base-url}")
    private String productServiceBaseUrl;

    public void notifyProductService(String sourceApi, String sourceMethod, String requestId, String details) {
        String resolvedRequestId = requestId == null || requestId.isBlank()
                ? UUID.randomUUID().toString()
                : requestId;

        ServiceInteractionRequest payload = new ServiceInteractionRequest();
        payload.setSourceService("SHOP-MS");
        payload.setSourceApi(sourceApi);
        payload.setSourceMethod(sourceMethod);
        payload.setRequestId(resolvedRequestId);
        payload.setDetails(details);
        payload.setTimestamp(Instant.now());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Request-ID", resolvedRequestId);
        headers.set("X-Source-Service", "SHOP-MS");

        HttpEntity<ServiceInteractionRequest> requestEntity = new HttpEntity<>(payload, headers);
        ResponseEntity<ServiceInteractionResponse> response = restTemplate.exchange(
                productServiceBaseUrl + "/integration/interactions",
                HttpMethod.POST,
                requestEntity,
                ServiceInteractionResponse.class
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Product service interaction callback failed");
        }

        log.info("Interaction sent to PRODUCT-MS sourceApi={} requestId={}", sourceApi, resolvedRequestId);
    }
}
