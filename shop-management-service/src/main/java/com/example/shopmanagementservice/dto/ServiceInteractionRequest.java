package com.example.shopmanagementservice.dto;

import java.time.Instant;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ServiceInteractionRequest {

    private String sourceService;
    private String sourceApi;
    private String sourceMethod;
    private String requestId;
    private String details;
    private Instant timestamp;
}
