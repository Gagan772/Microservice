package com.example.shopmanagementservice.service;

import com.example.shopmanagementservice.dto.CreateOrderRequest;
import com.example.shopmanagementservice.dto.OrderResponse;
import com.example.shopmanagementservice.entity.OrderEntity;
import com.example.shopmanagementservice.mapper.OrderMapper;
import com.example.shopmanagementservice.repository.OrderRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final ProductStockClient productStockClient;
    private final ProductInteractionClient productInteractionClient;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request, String requestId) {
        productStockClient.reduceStock(request.getProductId(), request.getQuantity(), requestId);

        OrderEntity order = OrderEntity.builder()
                .customerId(request.getCustomerId())
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .status("CREATED")
                .createdAt(Instant.now())
                .build();

        OrderEntity saved = orderRepository.save(order);
        productInteractionClient.notifyProductService(
                "/orders",
                "POST",
                requestId,
                "Order created with id=" + saved.getId() + ", productId=" + saved.getProductId());
        log.info("Order created successfully with id={}", saved.getId());
        return orderMapper.toResponse(saved);
    }

    public OrderResponse getOrderById(Long id, String requestId) {
        OrderEntity order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for id=" + id));
        productInteractionClient.notifyProductService(
                "/orders/{id}",
                "GET",
                requestId,
                "Order fetched for id=" + id);
        return orderMapper.toResponse(order);
    }

    public List<OrderResponse> getOrders(String requestId) {
        List<OrderResponse> orders = orderRepository.findAll().stream().map(orderMapper::toResponse).toList();
        productInteractionClient.notifyProductService(
                "/graphql#getOrders",
                "GRAPHQL",
                requestId,
                "Order list queried. totalOrders=" + orders.size());
        return orders;
    }
}
