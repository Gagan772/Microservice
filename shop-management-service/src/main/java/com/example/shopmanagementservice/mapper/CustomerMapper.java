package com.example.shopmanagementservice.mapper;

import com.example.shopmanagementservice.dto.CustomerResponse;
import com.example.shopmanagementservice.entity.Customer;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerResponse toResponse(Customer customer);
}
