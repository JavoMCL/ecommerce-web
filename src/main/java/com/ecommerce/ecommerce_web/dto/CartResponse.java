package com.ecommerce.ecommerce_web.dto;

import java.util.List;

public record CartResponse(List<CartItemDTO> items, double total) {
}
