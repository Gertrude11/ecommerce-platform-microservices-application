package com.ecommerce.inventory.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "inventory")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer reservedQuantity;

    @Builder.Default
    private boolean active = true;

    @Column(nullable = false)
    private Integer reorderThreshold;

    @Column(nullable = false)
    private Integer reorderQuantity;

    private String supplierId;
    private String location;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (reservedQuantity == null) {
            reservedQuantity = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isAvailable(int requestedQuantity) {
        return (quantity - reservedQuantity) >= requestedQuantity;
    }

    public void reserve(int quantity) {
        if (!isAvailable(quantity)) {
            throw new IllegalArgumentException("Insufficient inventory");
        }
        this.reservedQuantity += quantity;
    }

    public void release(int quantity) {
        if (this.reservedQuantity < quantity) {
            throw new IllegalArgumentException("Cannot release more than reserved");
        }
        this.reservedQuantity -= quantity;
    }

    public void addStock(int quantity) {
        this.quantity += quantity;
    }

    public void removeStock(int quantity) {
        if (this.quantity < quantity) {
            throw new IllegalArgumentException("Insufficient stock");
        }
        this.quantity -= quantity;
    }

    public boolean isLowStock() {
        return (quantity - reservedQuantity) < reorderThreshold;
    }
}