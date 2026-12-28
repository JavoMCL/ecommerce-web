package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.dto.ProductDTO;
import com.ecommerce.ecommerce_web.service.ProductService;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DetailController {

    private final ProductService productService;

    public DetailController(ProductService productoService) {
        this.productService = productoService;
    }

    @GetMapping("/product/{id}")
    public ProductDTO showProductDetails(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found");
        }
        return product;
    }

}
