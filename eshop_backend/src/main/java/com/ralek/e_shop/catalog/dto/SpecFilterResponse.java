package com.ralek.e_shop.catalog.dto;

import com.ralek.e_shop.catalog.product.SpecificationKind;

import java.util.List;

public record SpecFilterResponse(String key, SpecificationKind kind, String unit, List<String> values) {
}
