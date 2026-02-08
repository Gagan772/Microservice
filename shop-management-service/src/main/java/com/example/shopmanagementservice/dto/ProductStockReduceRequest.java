package com.example.shopmanagementservice.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProductStockReduceRequest {

    Long productId;
    Integer quantity;
}
