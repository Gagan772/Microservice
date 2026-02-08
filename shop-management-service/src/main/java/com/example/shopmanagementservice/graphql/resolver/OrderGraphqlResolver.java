package com.example.shopmanagementservice.graphql.resolver;

import com.example.shopmanagementservice.dto.OrderResponse;
import com.example.shopmanagementservice.service.OrderService;
import java.util.UUID;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class OrderGraphqlResolver {

    private final OrderService orderService;

    @QueryMapping
    public List<OrderResponse> getOrders() {
        return orderService.getOrders(UUID.randomUUID().toString());
    }
}
