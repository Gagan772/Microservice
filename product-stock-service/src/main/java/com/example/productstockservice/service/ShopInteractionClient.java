package com.example.productstockservice.service;

import com.example.productstockservice.dto.ServiceInteractionRequest;
import com.example.productstockservice.dto.ServiceInteractionResponse;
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
public class ShopInteractionClient {

    private final RestTemplate restTemplate;

    @Value("${shop.service.base-url}")
    private String shopServiceBaseUrl;

    public void notifyShopService(String sourceApi, String sourceMethod, String requestId, String details) {
        String resolvedRequestId = requestId == null || requestId.isBlank()
                ? UUID.randomUUID().toString()
                : requestId;

        ServiceInteractionRequest payload = new ServiceInteractionRequest();
        payload.setSourceService("PRODUCT-MS");
        payload.setSourceApi(sourceApi);
        payload.setSourceMethod(sourceMethod);
        payload.setRequestId(resolvedRequestId);
        payload.setDetails(details);
        payload.setTimestamp(Instant.now());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Request-ID", resolvedRequestId);
        headers.set("X-Source-Service", "PRODUCT-MS");

        HttpEntity<ServiceInteractionRequest> requestEntity = new HttpEntity<>(payload, headers);
        ResponseEntity<ServiceInteractionResponse> response = restTemplate.exchange(
                shopServiceBaseUrl + "/integration/interactions",
                HttpMethod.POST,
                requestEntity,
                ServiceInteractionResponse.class
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
            throw new IllegalStateException("Shop service interaction callback failed");
        }

        log.info("Interaction sent to SHOP-MS sourceApi={} requestId={}", sourceApi, resolvedRequestId);
    }
}
