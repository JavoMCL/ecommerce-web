package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.dto.CategoryDTO;
import com.ecommerce.ecommerce_web.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import com.ecommerce.ecommerce_web.exception.InvalidInputException;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin("*")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryDTO>> listCategories() {
        List<CategoryDTO> categories = categoryService.listCategoriesAsDTO();
        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDTO> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        if (category == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        return ResponseEntity.ok(category);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody CategoryDTO categoryDTO) {
        validateCategoryName(categoryDTO);
        CategoryDTO createdCategory = categoryService.addCategoryDTO(categoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCategory);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoryDTO> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO categoryDTO) {
        validateCategoryName(categoryDTO);
        if (categoryService.getCategoryById(id) == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        CategoryDTO updatedCategory = categoryService.updateCategoryDTO(id, categoryDTO);
        return ResponseEntity.ok(updatedCategory);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCategory(@PathVariable(value = "id") Long categoryId) {
        CategoryDTO existingCategory = categoryService.getCategoryById(categoryId);
        if (existingCategory == null) {
            throw new ResourceNotFoundException("Category not found");
        }
        categoryService.deleteCategory(categoryService.convertToEntity(existingCategory));
        return ResponseEntity.noContent().build();
    }

    private void validateCategoryName(CategoryDTO categoryDTO) {
        if (categoryDTO.getName() == null || categoryDTO.getName().trim().isEmpty()) {
            throw new InvalidInputException("Category name cannot be empty");
        }
        categoryDTO.setName(categoryDTO.getName().trim());
    }
}


