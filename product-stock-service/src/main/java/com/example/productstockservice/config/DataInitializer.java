package com.example.productstockservice.config;

import com.example.productstockservice.entity.Product;
import com.example.productstockservice.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(Product.builder()
                        .name("Laptop Pro 14")
                        .description("High performance laptop")
                        .price(new BigDecimal("1499.99"))
                        .stockQuantity(50)
                        .updatedAt(Instant.now())
                        .build());

                repository.save(Product.builder()
                        .name("Wireless Headphones")
                        .description("Noise cancelling headphones")
                        .price(new BigDecimal("199.99"))
                        .stockQuantity(120)
                        .updatedAt(Instant.now())
                        .build());
            }
        };
    }
}
