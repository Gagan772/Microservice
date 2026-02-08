package com.example.shopmanagementservice.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrderResponse {

    Long id;
    Long customerId;
    Long productId;
    Integer quantity;
    String status;
    Instant createdAt;
}
