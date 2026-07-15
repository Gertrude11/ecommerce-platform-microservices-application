package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryRequest;
import com.ecommerce.inventory.dto.InventoryResponse;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional
    public InventoryResponse createInventory(InventoryRequest request) {
        if (inventoryRepository.existsByProductId(request.getProductId())) {
            throw new IllegalArgumentException("Inventory already exists for product: " + request.getProductId());
        }

        Inventory inventory = Inventory.builder()
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .reservedQuantity(0)
                .reorderThreshold(request.getReorderThreshold())
                .reorderQuantity(request.getReorderQuantity())
                .supplierId(request.getSupplierId())
                .location(request.getLocation())
                .active(true)
                .build();

        inventory = inventoryRepository.save(inventory);
        log.info("Inventory created for product: {}", inventory.getProductId());
        return mapToInventoryResponse(inventory);
    }

    public InventoryResponse getInventoryByProductId(String productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));
        return mapToInventoryResponse(inventory);
    }

    public boolean checkAvailability(String productId, int quantity) {
        return inventoryRepository.findByProductId(productId)
                .map(inventory -> inventory.isAvailable(quantity))
                .orElse(false);
    }

    @Transactional
    public void reserveStock(String productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        inventory.reserve(quantity);
        inventoryRepository.save(inventory);
        log.info("Reserved {} units for product: {}", quantity, productId);
    }

    @Transactional
    public void releaseStock(String productId, int quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        inventory.release(quantity);
        inventoryRepository.save(inventory);
        log.info("Released {} units for product: {}", quantity, productId);
    }

    @Transactional
    public InventoryResponse updateStock(String productId, int quantity, boolean isAddition) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Inventory not found for product: " + productId));

        if (isAddition) {
            inventory.addStock(quantity);
        } else {
            inventory.removeStock(quantity);
        }

        inventory = inventoryRepository.save(inventory);

        // Check if low stock
        if (inventory.isLowStock()) {
            log.warn("Low stock alert for product: {}. Available: {}, Threshold: {}",
                    productId, inventory.getQuantity() - inventory.getReservedQuantity(),
                    inventory.getReorderThreshold());
        }

        return mapToInventoryResponse(inventory);
    }

    public List<InventoryResponse> getLowStockItems() {
        return inventoryRepository.findLowStockItems().stream()
                .map(this::mapToInventoryResponse)
                .collect(Collectors.toList());
    }

    private InventoryResponse mapToInventoryResponse(Inventory inventory) {
        return InventoryResponse.builder()
                .id(inventory.getId())
                .productId(inventory.getProductId())
                .quantity(inventory.getQuantity())
                .reservedQuantity(inventory.getReservedQuantity())
                .availableQuantity(inventory.getQuantity() - inventory.getReservedQuantity())
                .reorderThreshold(inventory.getReorderThreshold())
                .reorderQuantity(inventory.getReorderQuantity())
                .supplierId(inventory.getSupplierId())
                .location(inventory.getLocation())
                .active(inventory.isActive())
                .createdAt(inventory.getCreatedAt())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}