package com.ecommerce.ecommerce_web.dto;

import java.util.List;

public record SearchResponse(String query, List<ProductDTO> results) {
}
