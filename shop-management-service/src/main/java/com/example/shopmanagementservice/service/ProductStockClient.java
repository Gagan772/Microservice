package com.example.shopmanagementservice.service;

import com.example.shopmanagementservice.dto.ProductStockReduceRequest;
import com.example.shopmanagementservice.dto.StockReduceResponse;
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
public class ProductStockClient {

    private final RestTemplate restTemplate;

    @Value("${product.service.base-url}")
    private String productServiceBaseUrl;

    public void reduceStock(Long productId, Integer quantity, String requestId) {
        ProductStockReduceRequest request = ProductStockReduceRequest.builder()
                .productId(productId)
                .quantity(quantity)
                .build();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Request-ID", requestId == null || requestId.isBlank() ? UUID.randomUUID().toString() : requestId);
        headers.set("X-Source-Service", "SHOP-MS");

        HttpEntity<ProductStockReduceRequest> entity = new HttpEntity<>(request, headers);
        ResponseEntity<StockReduceResponse> response = restTemplate.exchange(
                productServiceBaseUrl + "/stock/reduce",
                HttpMethod.PUT,
                entity,
                StockReduceResponse.class
        );

        if (!response.getStatusCode().is2xxSuccessful() || response.getBody() == null || !response.getBody().isSuccess()) {
            throw new IllegalStateException("Stock reduction failed for productId=" + productId);
        }

        log.info("Stock reduced successfully for productId={} quantity={}", productId, quantity);
    }
}
