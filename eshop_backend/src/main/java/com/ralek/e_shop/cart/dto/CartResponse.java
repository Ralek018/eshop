package com.ralek.e_shop.cart.dto;

import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.order.UserOrder;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(List<CartLineResponse> lines, BigDecimal totalAmount,
                           String currency, Integer count) {

    public static CartResponse from(List<CartLineResponse> cartLines){

        int count = cartLines.stream()
                .mapToInt(CartLineResponse::quantity)
                .sum();

        BigDecimal total = cartLines.stream()
                .map(CartLineResponse::totalPerProduct)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cartLines, total, ShopUtils.SHOP_CURRENCY, count);
    }
}
