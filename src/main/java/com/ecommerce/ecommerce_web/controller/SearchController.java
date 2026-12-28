package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.dto.ProductDTO;
import com.ecommerce.ecommerce_web.dto.SearchResponse;
import com.ecommerce.ecommerce_web.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SearchController {

    private final ProductService productService;

    public SearchController(ProductService productoService) {
        this.productService = productoService;
    }

    @GetMapping("/search")
    public SearchResponse searchProducts(@RequestParam("query") String query) {
        List<ProductDTO> results = productService.searchByNameOrDescription(query).stream()
                .map(productService::convertToDTO)
                .toList();
        return new SearchResponse(query, results);
    }
}
