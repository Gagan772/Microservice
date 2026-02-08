package com.example.shopmanagementservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StockReduceResponse {

    private boolean success;

    private String message;

    private Integer remainingStock;
}
