package com.example.productstockservice.soap.endpoint;

import com.example.productstockservice.service.ProductService;
import com.example.productstockservice.soap.wsdl.UpdateStockRequest;
import com.example.productstockservice.soap.wsdl.UpdateStockResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@RequiredArgsConstructor
public class StockSoapEndpoint {

    private static final String NAMESPACE_URI = "http://example.com/product/stock";

    private final ProductService productService;

    @PayloadRoot(namespace = NAMESPACE_URI, localPart = "UpdateStockRequest")
    @ResponsePayload
    public UpdateStockResponse updateStock(@RequestPayload UpdateStockRequest request) {
        Integer updatedQuantity = productService.updateStock(
                request.getProductId(),
                request.getQuantity(),
                UUID.randomUUID().toString());
        UpdateStockResponse response = new UpdateStockResponse();
        response.setProductId(request.getProductId());
        response.setUpdatedQuantity(updatedQuantity);
        response.setMessage("Stock updated successfully");
        return response;
    }
}
