package com.ecommerce.ecommerce_web.dto;

public record CartItemDTO(
        Long itemId,
        Long productId,
        String name,
        String description,
        Double price,
        String image,
        String imageType,
        int quantity,
        double lineTotal
) {
}
