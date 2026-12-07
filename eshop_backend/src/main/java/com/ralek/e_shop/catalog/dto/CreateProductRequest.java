package com.ralek.e_shop.catalog.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Map;

public record CreateProductRequest(@NotBlank @Size(max=150) String name,
                                   @NotBlank @Size(max=100) String manufacturer,
                                   @Size(max=2000) String description,
                                   @NotNull @Positive @Digits(integer=10, fraction=2) BigDecimal price,
                                   @NotNull @PositiveOrZero Integer stockQuantity,
                                   @NotNull Map<String,Object> specifications,
                                   @Size(max=500) String imageUrl,
                                   @NotNull Long categoryId) {
}
