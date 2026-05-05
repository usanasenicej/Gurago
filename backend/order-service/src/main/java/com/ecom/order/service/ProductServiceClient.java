package com.ecom.order.service;

import com.ecom.order.dto.ProductDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ProductServiceClient {
    
    @Autowired
    private WebClient.Builder webClientBuilder;

    public ProductDto getProductById(Long productId) {
        return webClientBuilder.build()
                .get()
                .uri("http://product-service/api/products/{id}", productId)
                .retrieve()
                .bodyToMono(ProductDto.class)
                .block();
    }

    public boolean updateStock(Long productId, Integer quantity) {
        Boolean result = webClientBuilder.build()
                .put()
                .uri("http://product-service/api/products/{id}/stock?quantity={quantity}", productId, quantity)
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();
        return result != null && result;
    }
}
