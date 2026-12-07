package com.ralek.e_shop.order.dto;

import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.order.OrderStatus;
import com.ralek.e_shop.order.UserOrder;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record UserOrderResponse(
        Long id,
        OrderStatus status,
        BigDecimal totalAmount,
        String currency,
        Instant createdAt,
        Instant reservationExpiresAt,
        ShippingAddressResponse shippingAddress,
        List<OrderLineResponse> lines) {

    public static UserOrderResponse from(UserOrder order){

        var list = order.getLines().stream()
                .map(OrderLineResponse::from)
                .toList();

        return new UserOrderResponse(order.getId(), order.getStatus(), order.getTotalAmount(), order.getCurrency(),
                order.getCreatedAt(), order.getReservationExpiresAt(),
                ShippingAddressResponse.from(order.getShippingAddress()), list);
    }
}
