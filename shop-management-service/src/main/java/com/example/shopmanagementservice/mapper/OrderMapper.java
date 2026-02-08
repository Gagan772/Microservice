package com.example.shopmanagementservice.mapper;

import com.example.shopmanagementservice.dto.OrderResponse;
import com.example.shopmanagementservice.entity.OrderEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    OrderResponse toResponse(OrderEntity entity);
}
