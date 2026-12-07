package com.ralek.e_shop.catalog.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockChangeRequest(@NotNull @Positive Integer quantity) {
}
