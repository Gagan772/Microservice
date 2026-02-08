package com.example.productstockservice.service;

import com.example.productstockservice.dto.ProductResponse;
import com.example.productstockservice.dto.ReduceStockRequest;
import com.example.productstockservice.dto.ReduceStockResponse;
import com.example.productstockservice.entity.Product;
import com.example.productstockservice.repository.ProductRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final ShopInteractionClient shopInteractionClient;

    public List<ProductResponse> getProducts(String requestId) {
        List<ProductResponse> products = productRepository.findAll().stream().map(this::toResponse).toList();
        shopInteractionClient.notifyShopService(
                "/products",
                "GET",
                requestId,
                "Product list queried. totalProducts=" + products.size());
        return products;
    }

    public ProductResponse getProductById(Long id, String requestId) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for id=" + id));
        shopInteractionClient.notifyShopService(
                "/products/{id}",
                "GET",
                requestId,
                "Product fetched for id=" + id);
        return toResponse(product);
    }

    @Transactional
    public ReduceStockResponse reduceStock(ReduceStockRequest request, String requestId, String sourceService) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found for id=" + request.getProductId()));

        if (product.getStockQuantity() < request.getQuantity()) {
            throw new IllegalStateException("Insufficient stock for productId=" + request.getProductId());
        }

        product.setStockQuantity(product.getStockQuantity() - request.getQuantity());
        product.setUpdatedAt(Instant.now());
        Product saved = productRepository.save(product);

        log.info("Stock reduced. requestId={} sourceService={} productId={} remaining={}",
                requestId, sourceService, saved.getId(), saved.getStockQuantity());
        shopInteractionClient.notifyShopService(
                "/stock/reduce",
                "PUT",
                requestId,
                "Stock reduced for productId=" + saved.getId() + ", remaining=" + saved.getStockQuantity());

        return ReduceStockResponse.builder()
                .success(true)
                .message("Stock reduced successfully")
                .remainingStock(saved.getStockQuantity())
                .build();
    }

    @Transactional
    public Integer updateStock(Long productId, Integer quantity, String requestId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found for id=" + productId));
        product.setStockQuantity(quantity);
        product.setUpdatedAt(Instant.now());
        Integer updatedQuantity = productRepository.save(product).getStockQuantity();
        shopInteractionClient.notifyShopService(
                "/ws#updateStock",
                "SOAP",
                requestId,
                "Stock updated for productId=" + productId + ", quantity=" + updatedQuantity);
        return updatedQuantity;
    }

    private ProductResponse toResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}
