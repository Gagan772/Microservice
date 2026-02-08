package com.example.shopmanagementservice.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class CustomerResponse {

    Long id;
    String name;
    String email;
    Instant createdAt;
}
