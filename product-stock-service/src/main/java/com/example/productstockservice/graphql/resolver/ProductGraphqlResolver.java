package com.example.productstockservice.graphql.resolver;

import com.example.productstockservice.dto.ProductResponse;
import com.example.productstockservice.service.ProductService;
import java.util.UUID;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ProductGraphqlResolver {

    private final ProductService productService;

    @QueryMapping
    public List<ProductResponse> getProducts() {
        return productService.getProducts(UUID.randomUUID().toString());
    }
}
