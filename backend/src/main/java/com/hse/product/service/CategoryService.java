package com.hse.product.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hse.exception.ConflictException;
import com.hse.exception.ResourceNotFoundException;
import com.hse.product.api.CategoryRequest;
import com.hse.product.api.CategoryResponse;
import com.hse.product.persistence.CategoryEntity;
import com.hse.product.persistence.CategoryRepository;
import com.hse.product.persistence.ProductRepository;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getTree() {
        List<CategoryEntity> categories = categoryRepository.findAllByOrderByNameAsc();
        Map<Long, CategoryResponse> nodes = new LinkedHashMap<>();

        for (CategoryEntity category : categories) {
            nodes.put(category.getId(), toResponse(category, true));
        }

        List<CategoryResponse> roots = new ArrayList<>();
        for (CategoryEntity category : categories) {
            CategoryResponse node = nodes.get(category.getId());
            if (category.getParent() == null) {
                roots.add(node);
                continue;
            }

            CategoryResponse parent = nodes.get(category.getParent().getId());
            if (parent == null) {
                LOGGER.warn("Category id={} references unknown parent id={}; exposing it as a root",
                        category.getId(), category.getParent().getId());
                roots.add(node);
            } else {
                parent.children().add(node);
            }
        }
        return roots;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        List<CategoryResponse> result = categoryRepository.findAllByOrderByNameAsc().stream()
                .map(category -> toResponse(category, false))
                .toList();
        return result;
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(findCategory(id), false);
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        CategoryEntity parent = resolveParent(request.parentId());
        ensureUniqueSiblingName(name, request.parentId(), null);

        CategoryEntity category = new CategoryEntity();
        category.setName(name);
        category.setDescription(trimToNull(request.description()));
        category.setParent(parent);
        CategoryEntity saved = categoryRepository.save(category);
        LOGGER.info("Created category id={} name='{}' parentId={}", saved.getId(), saved.getName(), parentIdOf(saved));
        return toResponse(saved, false);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        CategoryEntity category = findCategory(id);
        String name = request.name().trim();
        CategoryEntity parent = resolveParent(request.parentId());
        ensureNoCycle(category, parent);
        ensureUniqueSiblingName(name, request.parentId(), id);

        category.setName(name);
        category.setDescription(trimToNull(request.description()));
        category.setParent(parent);
        CategoryEntity saved = categoryRepository.save(category);
        LOGGER.info("Updated category id={} name='{}' parentId={}", saved.getId(), saved.getName(), parentIdOf(saved));
        return toResponse(saved, false);
    }

    @Transactional
    public void delete(Long id) {
        CategoryEntity category = findCategory(id);

        if (categoryRepository.countByParentId(id) > 0) {
            LOGGER.warn("Cannot delete category id={}: it still has child categories", id);
            throw new ConflictException("Cannot delete a category that still has child categories.");
        }
        if (productRepository.countByCategoryId(id) > 0) {
            LOGGER.warn("Cannot delete category id={}: it still contains products", id);
            throw new ConflictException("Cannot delete a category that still contains products.");
        }
        categoryRepository.delete(category);
        LOGGER.info("Deleted category id={}", id);
    }

    @Transactional(readOnly = true)
    public Set<Long> getDescendantIds(Long id) {
        CategoryEntity root = findCategory(id);
        List<CategoryEntity> all = categoryRepository.findAllByOrderByNameAsc();

        Map<Long, List<CategoryEntity>> childrenByParent = new LinkedHashMap<>();
        for (CategoryEntity category : all) {
            Long parentId = parentIdOf(category);
            if (parentId != null) {
                childrenByParent.computeIfAbsent(parentId, ignored -> new ArrayList<>()).add(category);
            }
        }

        Set<Long> result = new LinkedHashSet<>();
        Deque<CategoryEntity> queue = new ArrayDeque<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            CategoryEntity current = queue.removeFirst();
            if (!result.add(current.getId())) {
                continue;
            }
            queue.addAll(childrenByParent.getOrDefault(current.getId(), List.of()));
        }
        LOGGER.trace("Category id={} resolves to {} category id(s) including descendants", id, result.size());
        return result;
    }

    @Transactional(readOnly = true)
    public CategoryEntity findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> {
                    LOGGER.warn("Category id={} was not found", id);
                    return new ResourceNotFoundException("Category " + id + " was not found.");
                });
    }

    private CategoryEntity resolveParent(Long parentId) {
        return parentId == null ? null : findCategory(parentId);
    }

    private CategoryResponse toResponse(CategoryEntity category, boolean withChildren) {
        List<CategoryResponse> children = withChildren ? new ArrayList<>() : List.of();
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                parentIdOf(category),
                productRepository.countByCategoryId(category.getId()),
                children
        );
    }

    private Long parentIdOf(CategoryEntity category) {
        return category.getParent() == null ? null : category.getParent().getId();
    }

    private void ensureNoCycle(CategoryEntity category, CategoryEntity newParent) {
        CategoryEntity cursor = newParent;
        while (cursor != null) {
            if (Objects.equals(cursor.getId(), category.getId())) {
                LOGGER.warn("Cannot move category id={} below itself or one of its descendants (newParentId={})",
                        category.getId(), newParent.getId());
                throw new ConflictException("A category cannot be moved below itself or one of its descendants.");
            }
            cursor = cursor.getParent();
        }
    }

    private void ensureUniqueSiblingName(String name, Long parentId, Long currentCategoryId) {
        boolean duplicate = categoryRepository.findAllByOrderByNameAsc().stream()
                .filter(existing -> !Objects.equals(existing.getId(), currentCategoryId))
                .filter(existing -> Objects.equals(parentIdOf(existing), parentId))
                .anyMatch(existing -> existing.getName().equalsIgnoreCase(name));

        if (duplicate) {
            LOGGER.warn("Category name '{}' already exists at level parentId={}", name, parentId);
            throw new ConflictException("A category named '" + name + "' already exists at this level.");
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
