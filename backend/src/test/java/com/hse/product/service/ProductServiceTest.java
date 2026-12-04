package com.hse.product.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hse.exception.ConflictException;
import com.hse.exception.ResourceNotFoundException;
import com.hse.product.api.ProductRequest;
import com.hse.product.api.ProductResponse;
import com.hse.product.persistence.CategoryEntity;
import com.hse.product.persistence.ProductEntity;
import com.hse.product.persistence.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private ProductService productService;

    @Test
    void createRejectsDuplicateSku() {
        when(productRepository.existsBySkuIgnoreCase("SKU-1")).thenReturn(true);

        assertThatThrownBy(() -> productService.create(request("SKU-1", 1L)))
                .isInstanceOf(ConflictException.class);
        verify(productRepository, never()).save(any());
    }

    @Test
    void createTrimsFieldsAndReturnsCategoryPath() {
        CategoryEntity laptops = category(3L, "Laptops",
                category(2L, "Computers", category(1L, "Electronics", null)));
        when(productRepository.existsBySkuIgnoreCase("SKU-1")).thenReturn(false);
        when(categoryService.findCategory(3L)).thenReturn(laptops);
        when(productRepository.save(any(ProductEntity.class))).thenAnswer(invocation -> {
            ProductEntity product = invocation.getArgument(0);
            ReflectionTestUtils.setField(product, "id", 10L);
            return product;
        });

        ProductResponse response = productService.create(request(" SKU-1 ", 3L));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Test Product");
        assertThat(response.description()).isNull();
        assertThat(response.imageUrl()).isNull();
        assertThat(response.sku()).isEqualTo("SKU-1");
        assertThat(response.categoryPath()).isEqualTo("Electronics / Computers / Laptops");
    }

    @Test
    void findAllFiltersBySearchIgnoringCase() {
        CategoryEntity audio = category(1L, "Audio", null);
        when(productRepository.findAllByOrderByNameAsc()).thenReturn(List.of(
                product(1L, "Wireless Headphones", "SKU-A", audio),
                product(2L, "USB Cable", "SKU-B", audio)
        ));

        List<ProductResponse> result = productService.findAll(null, false, " HEADPHONES ");

        assertThat(result).extracting(ProductResponse::name).containsExactly("Wireless Headphones");
    }

    @Test
    void findAllUsesDescendantIdsWhenRequested() {
        CategoryEntity audio = category(1L, "Audio", null);
        when(categoryService.getDescendantIds(1L)).thenReturn(Set.of(1L, 2L));
        when(productRepository.findByCategoryIdInOrderByNameAsc(Set.of(1L, 2L)))
                .thenReturn(List.of(product(1L, "Speaker", "SKU-A", audio)));

        List<ProductResponse> result = productService.findAll(1L, true, null);

        assertThat(result).extracting(ProductResponse::sku).containsExactly("SKU-A");
    }

    @Test
    void getByIdRejectsUnknownProduct() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    private static ProductRequest request(String sku, Long categoryId) {
        return new ProductRequest(
                " Test Product ",
                "  ",
                new BigDecimal("10.00"),
                5,
                sku,
                " ",
                categoryId
        );
    }

    private static CategoryEntity category(Long id, String name, CategoryEntity parent) {
        CategoryEntity category = new CategoryEntity();
        category.setName(name);
        category.setParent(parent);
        ReflectionTestUtils.setField(category, "id", id);
        return category;
    }

    private static ProductEntity product(Long id, String name, String sku, CategoryEntity category) {
        ProductEntity product = new ProductEntity();
        product.setName(name);
        product.setPrice(new BigDecimal("10.00"));
        product.setStock(1);
        product.setSku(sku);
        product.setCategory(category);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }
}
