package com.ecommerce.gateway.controller;

import com.ecommerce.common.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<?>> userServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error("User service is temporarily unavailable. Please try again later.",
                        HttpStatus.SERVICE_UNAVAILABLE.value()));
    }

    @GetMapping("/product")
    public ResponseEntity<ApiResponse<?>> productServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error("Product service is temporarily unavailable. Please try again later.",
                        HttpStatus.SERVICE_UNAVAILABLE.value()));
    }

    @GetMapping("/order")
    public ResponseEntity<ApiResponse<?>> orderServiceFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(ApiResponse.error("Order service is temporarily unavailable. Please try again later.",
                        HttpStatus.SERVICE_UNAVAILABLE.value()));
    }
}