package com.hse.product.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hse.exception.ConflictException;
import com.hse.product.api.CategoryRequest;
import com.hse.product.api.CategoryResponse;
import com.hse.product.persistence.CategoryEntity;
import com.hse.product.persistence.CategoryRepository;
import com.hse.product.persistence.ProductRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void createRejectsDuplicateSiblingName() {
        when(categoryRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(category(1L, "Gadgets", null)));

        assertThatThrownBy(() -> categoryService.create(new CategoryRequest(" gadgets ", null, null)))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void createTrimsNameAndStoresBlankDescriptionAsNull() {
        when(categoryRepository.findAllByOrderByNameAsc()).thenReturn(List.of());
        when(categoryRepository.save(any(CategoryEntity.class))).thenAnswer(invocation -> {
            CategoryEntity saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 7L);
            return saved;
        });
        when(productRepository.countByCategoryId(7L)).thenReturn(0L);

        CategoryResponse response = categoryService.create(
                new CategoryRequest("  Gadgets  ", "   ", null));

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.name()).isEqualTo("Gadgets");
        assertThat(response.description()).isNull();
        assertThat(response.parentId()).isNull();
    }

    @Test
    void deleteRejectsCategoryWithChildren() {
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(category(1L, "Root", null)));
        when(categoryRepository.countByParentId(1L)).thenReturn(1L);

        assertThatThrownBy(() -> categoryService.delete(1L))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void deleteRejectsCategoryContainingProducts() {
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(category(1L, "Root", null)));
        when(categoryRepository.countByParentId(1L)).thenReturn(0L);
        when(productRepository.countByCategoryId(1L)).thenReturn(2L);

        assertThatThrownBy(() -> categoryService.delete(1L))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void updateRejectsMovingCategoryBelowItsDescendant() {
        CategoryEntity root = category(1L, "Root", null);
        CategoryEntity child = category(2L, "Child", root);
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(root));
        when(categoryRepository.findById(2L)).thenReturn(java.util.Optional.of(child));

        assertThatThrownBy(() -> categoryService.update(1L, new CategoryRequest("Root", null, 2L)))
                .isInstanceOf(ConflictException.class);
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void getDescendantIdsReturnsWholeSubtree() {
        CategoryEntity root = category(1L, "Root", null);
        CategoryEntity child = category(2L, "Child", root);
        CategoryEntity grandChild = category(3L, "Grand Child", child);
        CategoryEntity unrelated = category(4L, "Unrelated", null);
        when(categoryRepository.findById(1L)).thenReturn(java.util.Optional.of(root));
        when(categoryRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(root, child, grandChild, unrelated));

        Set<Long> ids = categoryService.getDescendantIds(1L);

        assertThat(ids).containsExactlyInAnyOrder(1L, 2L, 3L);
    }

    private static CategoryEntity category(Long id, String name, CategoryEntity parent) {
        CategoryEntity category = new CategoryEntity();
        category.setName(name);
        category.setParent(parent);
        ReflectionTestUtils.setField(category, "id", id);
        return category;
    }
}
