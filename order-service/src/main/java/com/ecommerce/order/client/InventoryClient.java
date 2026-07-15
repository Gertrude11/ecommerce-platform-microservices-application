package com.ecommerce.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "INVENTORY-SERVICE")
public interface InventoryClient {

    @GetMapping("/api/inventory/{productId}/availability")
    boolean checkAvailability(@PathVariable("productId") String productId,
                              @RequestParam int quantity);

    @PostMapping("/api/inventory/reserve")
    void reserveStock(@RequestParam String productId, @RequestParam int quantity);

    @PostMapping("/api/inventory/release")
    void releaseStock(@RequestParam String productId, @RequestParam int quantity);
}
