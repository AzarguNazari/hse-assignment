package com.hse.product.api;

import java.util.List;
import org.springframework.web.bind.annotation.RestController;

import com.hse.product.service.ProductService;

@RestController
class ProductController implements ProductApi {

    private final ProductService productService;

    ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public List<ProductResponse> list(Long categoryId, boolean includeDescendants, String search) {
        return productService.findAll(categoryId, includeDescendants, search);
    }

    @Override
    public ProductResponse get(Long id) {
        return productService.getById(id);
    }

    @Override
    public ProductResponse create(ProductRequest request) {
        return productService.create(request);
    }

    @Override
    public ProductResponse update(Long id, ProductRequest request) {
        return productService.update(id, request);
    }

    @Override
    public void delete(Long id) {
        productService.delete(id);
    }
}
