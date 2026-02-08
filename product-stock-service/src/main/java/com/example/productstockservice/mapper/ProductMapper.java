package com.example.productstockservice.mapper;

import com.example.productstockservice.dto.ProductResponse;
import com.example.productstockservice.entity.Product;
import org.mapstruct.Mapper;

@Mapper
public interface ProductMapper {

    ProductResponse toResponse(Product product);
}
