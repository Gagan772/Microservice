package com.example.shopmanagementservice.service;

import com.example.shopmanagementservice.dto.CustomerResponse;
import com.example.shopmanagementservice.entity.Customer;
import com.example.shopmanagementservice.mapper.CustomerMapper;
import com.example.shopmanagementservice.repository.CustomerRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final ProductInteractionClient productInteractionClient;

    public List<CustomerResponse> getCustomers(String requestId) {
        List<CustomerResponse> customers = customerRepository.findAll().stream().map(customerMapper::toResponse).toList();
        productInteractionClient.notifyProductService(
                "/customers",
                "GET",
                requestId,
                "Customer list queried. totalCustomers=" + customers.size());
        return customers;
    }

    public CustomerResponse createCustomer(String name, String email, String requestId) {
        Customer customer = Customer.builder()
                .name(name)
                .email(email)
                .createdAt(Instant.now())
                .build();

        CustomerResponse saved = customerMapper.toResponse(customerRepository.save(customer));
        productInteractionClient.notifyProductService(
                "/ws#createCustomer",
                "SOAP",
                requestId,
                "Customer created via SOAP with id=" + saved.getId());
        return saved;
    }
}
