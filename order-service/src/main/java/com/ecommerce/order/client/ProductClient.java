package com.ecommerce.order.client;

import com.ecommerce.order.dto.ProductDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "PRODUCT-SERVICE")
public interface ProductClient {

    @GetMapping("/api/products/{id}")
    ProductDTO getProduct(@PathVariable("id") String id);

    @PatchMapping("/api/products/{id}/stock")
    void updateStock(@PathVariable("id") String id, @RequestParam int quantity);
}

