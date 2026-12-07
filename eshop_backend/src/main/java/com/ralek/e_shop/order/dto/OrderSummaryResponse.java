package com.ralek.e_shop.order.dto;

import com.ralek.e_shop.order.OrderStatus;
import com.ralek.e_shop.order.UserOrder;

import java.math.BigDecimal;
import java.time.Instant;

public record OrderSummaryResponse(
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt) {

    public static OrderSummaryResponse from(UserOrder order) {
        return new OrderSummaryResponse(order.getId(), order.getStatus(), order.getTotalAmount(),
                order.getCurrency(), order.getCreatedAt());
    }
}