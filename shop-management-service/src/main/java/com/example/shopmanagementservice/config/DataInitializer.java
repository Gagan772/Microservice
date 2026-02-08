package com.example.shopmanagementservice.config;

import com.example.shopmanagementservice.entity.Customer;
import com.example.shopmanagementservice.repository.CustomerRepository;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(Customer.builder().name("Alice Johnson").email("alice@example.com").createdAt(Instant.now()).build());
                repository.save(Customer.builder().name("Bob Smith").email("bob@example.com").createdAt(Instant.now()).build());
            }
        };
    }
}
