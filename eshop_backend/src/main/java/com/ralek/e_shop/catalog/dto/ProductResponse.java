package com.ralek.e_shop.catalog.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ProductResponse(Long id, String name, String manufacturer, String description,
                              BigDecimal price, int stockQuantity, String imageUrl,
                              Long categoryId, Map<String,Object> specifications, boolean active) {
}
