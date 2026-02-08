package com.example.shopmanagementservice.soap.endpoint;

import com.example.shopmanagementservice.dto.CustomerResponse;
import com.example.shopmanagementservice.service.CustomerService;
import com.example.shopmanagementservice.soap.wsdl.CreateCustomerRequest;
import com.example.shopmanagementservice.soap.wsdl.CreateCustomerResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@RequiredArgsConstructor
public class CustomerSoapEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/shop/customer";

    private final CustomerService customerService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "CreateCustomerRequest")
    @ResponsePayload
    public CreateCustomerResponse createCustomer(@RequestPayload CreateCustomerRequest request) {
        CustomerResponse customer = customerService.createCustomer(
                request.getName(),
                request.getEmail(),
                UUID.randomUUID().toString());
        CreateCustomerResponse response = new CreateCustomerResponse();
        response.setId(customer.getId());
        response.setName(customer.getName());
        response.setEmail(customer.getEmail());
        return response;
    }
}
