package com.ralek.e_shop.catalog.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record ChangePriceRequest(@NotNull @Positive @Digits(integer=10, fraction=2) BigDecimal price) {
}
