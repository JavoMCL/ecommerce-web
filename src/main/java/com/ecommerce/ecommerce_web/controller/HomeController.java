package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.repository.CategoryRepository;
import com.ecommerce.ecommerce_web.repository.ProductRepository;
import com.ecommerce.ecommerce_web.dto.CategoryDTO;
import com.ecommerce.ecommerce_web.dto.HomeResponse;
import com.ecommerce.ecommerce_web.dto.ProductDTO;
import com.ecommerce.ecommerce_web.model.Product;
import com.ecommerce.ecommerce_web.service.CategoryService;
import com.ecommerce.ecommerce_web.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class HomeController {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final ProductService productService;

    public HomeController(CategoryRepository categoryRepo,
                          ProductRepository productRepo,
                          CategoryService categoryService,
                          ProductService productService) {
        this.categoryRepository = categoryRepo;
        this.productRepository = productRepo;
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping("/")
    public HomeResponse home() {
        List<Product> latestProducts = productRepository.findTop10ByAvailableTrueOrderByIdDesc();
        List<ProductDTO> latestProductsDto = latestProducts.stream().map(productService::convertToDTO).toList();
        List<CategoryDTO> categories = categoryRepository.findAll().stream().map(categoryService::convertToDTO).toList();
        return new HomeResponse("TecByte", latestProductsDto, categories);
    }
}
