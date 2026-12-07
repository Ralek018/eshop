package com.ralek.e_shop.catalog.product;

import java.math.BigDecimal;
import java.util.List;

public record ProductFilter(BigDecimal minPrice, BigDecimal maxPrice, List<String> brand, Boolean inStock) {
}
