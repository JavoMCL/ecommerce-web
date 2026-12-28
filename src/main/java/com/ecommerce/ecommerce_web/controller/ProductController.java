package com.ecommerce.ecommerce_web.controller;

import com.ecommerce.ecommerce_web.dto.ProductDTO;
import com.ecommerce.ecommerce_web.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_web.model.Product;
import com.ecommerce.ecommerce_web.service.ProductService;

import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin("*")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<List<ProductDTO>> listProducts() {
        List<ProductDTO> products = productService.listProductsAsDTO();
        return ResponseEntity.ok(products);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Long id) {
        ProductDTO product = productService.getProductById(id);
        if (product == null) {
            throw new ResourceNotFoundException("Product not found");
        }
        return ResponseEntity.ok(product);
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        Product product = productService.get(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        byte[] image = product.getImageBytes();

        if (image == null || image.length == 0) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = MediaType.APPLICATION_OCTET_STREAM;

        if (product.getImageType() != null && !product.getImageType().isBlank()) {
            try {
                mediaType = MediaType.parseMediaType(product.getImageType());
            } catch (InvalidMediaTypeException ignored) {
                mediaType = MediaType.APPLICATION_OCTET_STREAM;
            }
        }

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(image);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> createProduct(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") Double price,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "available", required = false, defaultValue = "true") boolean available,
            @RequestParam(value = "stock", required = false, defaultValue = "0") int stock
    ) throws IOException {

        ProductDTO productDTO = new ProductDTO();
        productDTO.setName(name);
        productDTO.setDescription(description);
        productDTO.setPrice(price);
        productDTO.setCategoryId(categoryId);
        productDTO.setAvailable(available);
        productDTO.setStock(stock);
        ProductDTO created = productService.addProductDTO(productDTO, image);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ProductDTO> updateProduct(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") Double price,
            @RequestParam("categoryId") Long categoryId,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "available", required = false) Boolean available,
            @RequestParam(value = "stock", required = false) Integer stock
    ) throws IOException {

        ProductDTO existing = productService.getProductById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Product not found");
        }
        existing.setName(name);
        existing.setDescription(description);
        existing.setPrice(price);
        existing.setCategoryId(categoryId);
        if (available != null) {
            existing.setAvailable(available);
        }
        if (stock != null) {
            existing.setStock(stock);
        }
        ProductDTO updated = productService.updateProductDTO(id, existing, image);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        Product product = productService.get(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        productService.deleteProduct(product);
        return ResponseEntity.noContent().build();
    }
}