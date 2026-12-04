package com.hse.product.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hse.exception.ConflictException;
import com.hse.exception.ResourceNotFoundException;
import com.hse.product.api.ProductRequest;
import com.hse.product.api.ProductResponse;
import com.hse.product.persistence.CategoryEntity;
import com.hse.product.persistence.ProductEntity;
import com.hse.product.persistence.ProductRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;

    public ProductService(ProductRepository productRepository, CategoryService categoryService) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll(Long categoryId, boolean includeDescendants, String search) {
        List<ProductEntity> products;
        if (categoryId == null) {
            products = productRepository.findAllByOrderByNameAsc();
        } else {
            categoryService.findCategory(categoryId);
            if (includeDescendants) {
                Set<Long> categoryIds = categoryService.getDescendantIds(categoryId);
                products = productRepository.findByCategoryIdInOrderByNameAsc(categoryIds);
            } else {
                products = productRepository.findByCategoryIdOrderByNameAsc(categoryId);
            }
        }

        String needle = search == null ? null : search.trim().toLowerCase(Locale.ROOT);
        if (needle != null && !needle.isEmpty()) {
            products = products.stream()
                    .filter(product -> matches(product, needle))
                    .toList();
        }

        List<ProductResponse> result = products.stream().map(this::toResponse).toList();
        return result;
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(findProduct(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            LOGGER.warn("Cannot create product: SKU '{}' already exists", sku);
            throw new ConflictException("A product with SKU '" + sku + "' already exists.");
        }

        CategoryEntity category = categoryService.findCategory(request.categoryId());
        ProductEntity product = new ProductEntity();
        product.setName(request.name().trim());
        product.setDescription(trimToNull(request.description()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setSku(sku);
        product.setImageUrl(trimToNull(request.imageUrl()));
        product.setCategory(category);
        ProductEntity saved = productRepository.save(product);
        LOGGER.info("Created product id={} sku='{}' categoryId={}", saved.getId(), saved.getSku(), category.getId());
        return toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        ProductEntity product = findProduct(id);
        String sku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCaseAndIdNot(sku, id)) {
            LOGGER.warn("Cannot update product id={}: SKU '{}' already exists", id, sku);
            throw new ConflictException("A product with SKU '" + sku + "' already exists.");
        }

        CategoryEntity category = categoryService.findCategory(request.categoryId());
        product.setName(request.name().trim());
        product.setDescription(trimToNull(request.description()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setSku(sku);
        product.setImageUrl(trimToNull(request.imageUrl()));
        product.setCategory(category);
        ProductEntity saved = productRepository.save(product);
        LOGGER.info("Updated product id={} sku='{}' categoryId={}", saved.getId(), saved.getSku(), category.getId());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findProduct(id));
        LOGGER.info("Deleted product id={}", id);
    }

    private ProductEntity findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Product id={} was not found", id);
                    return new ResourceNotFoundException("Product " + id + " was not found.");
                });
    }

    private boolean matches(ProductEntity product, String needle) {
        return contains(product.getName(), needle)
                || contains(product.getDescription(), needle)
                || contains(product.getSku(), needle);
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    private ProductResponse toResponse(ProductEntity product) {
        CategoryEntity category = product.getCategory();
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stock(product.getStock())
                .sku(product.getSku())
                .imageUrl(product.getImageUrl())
                .categoryId(category.getId())
                .categoryName(category.getName())
                .categoryPath(buildCategoryPath(category))
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private static String buildCategoryPath(CategoryEntity category) {
        List<String> names = new ArrayList<>();
        CategoryEntity cursor = category;
        while (cursor != null) {
            names.add(0, cursor.getName());
            cursor = cursor.getParent();
        }
        return String.join(" / ", names);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
