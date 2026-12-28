package com.ecommerce.ecommerce_web.dto;

import java.util.List;

public record HomeResponse(String title, List<ProductDTO> latestProducts, List<CategoryDTO> categories) {
}
