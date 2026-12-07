package com.ralek.e_shop.order.dto;

import com.ralek.e_shop.order.OrderLine;

import java.math.BigDecimal;

public record OrderLineResponse(
        Long productId,
        String productName,
        String manufacturer,
        BigDecimal unitPrice,
        BigDecimal lineTotal,
        int quantity) {

    public static OrderLineResponse from(OrderLine line){

        BigDecimal lineTotal = line.getProductPrice().multiply(BigDecimal.valueOf(line.getQuantity()));

        return new OrderLineResponse(line.getProduct().getId(), line.getProductName(), line.getManufacturer(),
                line.getProductPrice(), lineTotal, line.getQuantity());
    }
}

