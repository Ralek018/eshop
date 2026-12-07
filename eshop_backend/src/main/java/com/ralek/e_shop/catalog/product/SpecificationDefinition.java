package com.ralek.e_shop.catalog.product;


public record SpecificationDefinition(
        String key, SpecificationKind kind, String unit) {
}
