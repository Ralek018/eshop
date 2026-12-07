package com.ralek.e_shop.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record UpdateProductRequest(@NotBlank @Size(max = 150) String name,
                                   @NotBlank @Size(max = 100) String manufacturer,
                                   @Size(max = 2000) String description,
                                   @Size(max = 500) String imageUrl,
                                   @NotNull Long categoryId,
                                   @NotNull Map<String,Object> specifications) {
}
