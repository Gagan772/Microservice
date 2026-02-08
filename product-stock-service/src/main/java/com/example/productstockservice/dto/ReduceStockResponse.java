package com.example.productstockservice.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ReduceStockResponse {

    boolean success;
    String message;
    Integer remainingStock;
}
