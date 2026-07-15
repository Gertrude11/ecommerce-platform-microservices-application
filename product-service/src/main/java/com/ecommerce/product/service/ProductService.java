package com.ecommerce.product.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.dto.ProductResponse;
import com.ecommerce.product.entity.Product;
import com.ecommerce.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + request.getSku() + " already exists");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .category(request.getCategory())
                .sku(request.getSku())
                .quantity(request.getQuantity())
                .imageUrl(request.getImageUrl())
                .images(request.getImages())
                .tags(request.getTags())
                .brand(request.getBrand())
                .model(request.getModel())
                .color(request.getColor())
                .size(request.getSize())
                .weight(request.getWeight())
                .dimensions(request.getDimensions())
                .active(true)
                .build();

        product = productRepository.save(product);
        log.info("Product created: {} with SKU: {}", product.getName(), product.getSku());
        return mapToProductResponse(product);
    }

    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findByActiveTrue(pageable)
                .map(this::mapToProductResponse);
    }

    public Page<ProductResponse> getInStockProducts(Pageable pageable) {
        return productRepository.findInStockProducts(pageable)
                .map(this::mapToProductResponse);
    }

    public ProductResponse getProductById(String id) {
        Product product = getProductEntityById(id);
        return mapToProductResponse(product);
    }

    public ProductResponse getProductBySku(String sku) {
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with SKU: " + sku));
        return mapToProductResponse(product);
    }

    public Page<ProductResponse> getProductsByCategory(String category, Pageable pageable) {
        return productRepository.findByCategoryAndActiveTrue(category, pageable)
                .map(this::mapToProductResponse);
    }

    public Page<ProductResponse> getProductsByBrand(String brand, Pageable pageable) {
        return productRepository.findByBrand(brand, pageable)
                .map(this::mapToProductResponse);
    }

    public Page<ProductResponse> getProductsByBrandAndCategory(String brand, String category, Pageable pageable) {
        return productRepository.findByBrandAndCategory(brand, category, pageable)
                .map(this::mapToProductResponse);
    }

    public Page<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchProducts(keyword, pageable)
                .map(this::mapToProductResponse);
    }

    public Page<ProductResponse> filterProductsByPrice(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceBetween(minPrice, maxPrice, pageable)
                .map(this::mapToProductResponse);
    }

    public List<String> getAllCategories() {
        return productRepository.findAllCategories();
    }

    public List<String> getAllBrands() {
        return productRepository.findAllBrands();
    }

    @Transactional
    public ProductResponse updateProduct(String id, ProductRequest request) {
        Product product = getProductEntityById(id);

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setImageUrl(request.getImageUrl());
        product.setImages(request.getImages());
        product.setTags(request.getTags());
        product.setBrand(request.getBrand());
        product.setModel(request.getModel());
        product.setColor(request.getColor());
        product.setSize(request.getSize());
        product.setWeight(request.getWeight());
        product.setDimensions(request.getDimensions());

        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new IllegalArgumentException("Product with SKU " + request.getSku() + " already exists");
        }
        product.setSku(request.getSku());

        product = productRepository.save(product);
        log.info("Product updated: {}", product.getId());
        return mapToProductResponse(product);
    }

    @Transactional
    public void deleteProduct(String id) {
        Product product = getProductEntityById(id);
        product.setActive(false);
        productRepository.save(product);
        log.info("Product deactivated: {}", id);
    }

    @Transactional
    public void updateStock(String productId, int quantity) {
        Product product = getProductEntityById(productId);

        int newQuantity = product.getQuantity() - quantity;
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
        }

        product.setQuantity(newQuantity);
        productRepository.save(product);
        log.info("Stock updated for product: {}, new quantity: {}", productId, newQuantity);
    }

    @Transactional
    public void addStock(String productId, int quantity) {
        Product product = getProductEntityById(productId);
        product.setQuantity(product.getQuantity() + quantity);
        productRepository.save(product);
        log.info("Stock added for product: {}, new quantity: {}", productId, product.getQuantity());
    }

    public List<ProductResponse> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold).stream()
                .map(this::mapToProductResponse)
                .toList();
    }

    public long getTotalProductCount() {
        return productRepository.countByActiveTrue();
    }

    public long getProductCountByCategory(String category) {
        return productRepository.countByCategory(category);
    }

    private Product getProductEntityById(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    private ProductResponse mapToProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(product.getCategory())
                .sku(product.getSku())
                .quantity(product.getQuantity())
                .imageUrl(product.getImageUrl())
                .images(product.getImages())
                .tags(product.getTags())
                .brand(product.getBrand())
                .model(product.getModel())
                .color(product.getColor())
                .size(product.getSize())
                .active(product.isActive())
                .inStock(product.isInStock())
                .weight(product.getWeight())
                .dimensions(product.getDimensions())
                .ratingCount(product.getRatingCount())
                .averageRating(product.getAverageRating())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}