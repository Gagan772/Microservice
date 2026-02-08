package com.example.shopmanagementservice.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ServiceInteractionResponse {

    String status;
    String targetService;
    String requestId;
    Instant receivedAt;
}
