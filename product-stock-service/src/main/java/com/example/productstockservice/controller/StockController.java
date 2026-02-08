package com.example.productstockservice.controller;

import com.example.productstockservice.dto.ReduceStockRequest;
import com.example.productstockservice.dto.ReduceStockResponse;
import com.example.productstockservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stock")
@RequiredArgsConstructor
public class StockController {

    private final ProductService productService;

    @PutMapping("/reduce")
    public ResponseEntity<ReduceStockResponse> reduceStock(
            @Valid @RequestBody ReduceStockRequest request,
            @RequestHeader(value = "X-Request-ID", required = false) String requestId,
            @RequestHeader(value = "X-Source-Service", required = false) String sourceService) {
        return ResponseEntity.ok(productService.reduceStock(request, requestId, sourceService));
    }
}
