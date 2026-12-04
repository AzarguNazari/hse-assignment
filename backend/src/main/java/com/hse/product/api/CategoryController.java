package com.hse.product.api;

import java.util.List;
import org.springframework.web.bind.annotation.RestController;

import com.hse.product.service.CategoryService;

@RestController
class CategoryController implements CategoryApi {

    private final CategoryService categoryService;

    CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    public List<CategoryResponse> tree() {
        return categoryService.getTree();
    }

    @Override
    public List<CategoryResponse> list() {
        return categoryService.getAll();
    }

    @Override
    public CategoryResponse get(Long id) {
        return categoryService.getById(id);
    }

    @Override
    public CategoryResponse create(CategoryRequest request) {
        return categoryService.create(request);
    }

    @Override
    public CategoryResponse update(Long id, CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @Override
    public void delete(Long id) {
        categoryService.delete(id);
    }
}
