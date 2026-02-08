package com.example.shopmanagementservice.repository;

import com.example.shopmanagementservice.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
