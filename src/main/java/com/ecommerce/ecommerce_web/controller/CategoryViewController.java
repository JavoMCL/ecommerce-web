package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.dto.CategoryDTO;
import com.ecommerce.ecommerce_web.dto.CategoryProductsResponse;
import com.ecommerce.ecommerce_web.dto.ProductDTO;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_web.repository.CategoryRepository;
import com.ecommerce.ecommerce_web.service.ProductService;
import com.ecommerce.ecommerce_web.model.Category;
import com.ecommerce.ecommerce_web.service.CategoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class CategoryViewController {

    private final CategoryRepository categoryRepository;
    private final ProductService productService;
    private final CategoryService categoryService;

    public CategoryViewController(CategoryRepository categoryRepo, ProductService productService, CategoryService categoryService) {
        this.categoryRepository = categoryRepo;
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/category/{id}")
    public CategoryProductsResponse showProductsByCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        CategoryDTO categoryDTO = categoryService.convertToDTO(category);
        List<ProductDTO> products = productService.listByCategoryAvailable(category).stream()
                .map(productService::convertToDTO)
                .toList();
        return new CategoryProductsResponse(categoryDTO, products);
    }
}
