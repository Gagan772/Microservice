package com.example.productstockservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductResponse {

    Long id;
    String name;
    String description;
    BigDecimal price;
    Integer stockQuantity;
    Instant updatedAt;
}
