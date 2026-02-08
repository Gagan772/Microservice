package com.example.shopmanagementservice.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ServiceInteractionEvent {

    String sourceService;
    String sourceApi;
    String sourceMethod;
    String requestId;
    String details;
    Instant sourceTimestamp;
    Instant receivedAt;
}
