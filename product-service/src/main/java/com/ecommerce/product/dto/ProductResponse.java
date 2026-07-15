package com.ecommerce.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private String sku;
    private Integer quantity;
    private String imageUrl;
    private List<String> images;
    private List<String> tags;
    private String brand;
    private String model;
    private String color;
    private String size;
    private boolean active;
    private boolean inStock;
    private Double weight;
    private String dimensions;
    private Integer ratingCount;
    private Double averageRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}