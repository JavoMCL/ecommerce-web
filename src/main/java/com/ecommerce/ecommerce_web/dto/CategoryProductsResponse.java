package com.ecommerce.ecommerce_web.dto;

import java.util.List;

public record CategoryProductsResponse(CategoryDTO category, List<ProductDTO> products) {
}
