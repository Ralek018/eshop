package com.ralek.e_shop.cart.dto;

import com.ralek.e_shop.cart.CartProduct;
import com.ralek.e_shop.catalog.product.Product;

import java.math.BigDecimal;

public record CartLineResponse(Long productId, String name, String manufacturer, String imageUrl,
                               BigDecimal unitPrice, Integer quantity, BigDecimal totalPerProduct,
                               boolean available, Integer stockQuantity) {

    public static CartLineResponse from(CartProduct cp){

        Product p = cp.getProduct();
        BigDecimal total = p.getPrice().multiply(BigDecimal.valueOf(cp.getQuantity()));
        boolean available = p.isActive() && p.getCategory().isVisible();

        return new CartLineResponse(p.getId(), p.getName(), p.getManufacturer(), p.getImageUrl(), p.getPrice(),
                cp.getQuantity(), total, available, p.getStockQuantity());
    }
}
