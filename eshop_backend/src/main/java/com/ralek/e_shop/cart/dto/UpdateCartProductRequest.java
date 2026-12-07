package com.ralek.e_shop.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateCartProductRequest(@NotNull @Positive Integer quantity) {
}
