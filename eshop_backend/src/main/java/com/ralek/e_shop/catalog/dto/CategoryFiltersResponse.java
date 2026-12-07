package com.ralek.e_shop.catalog.dto;

import java.util.List;

public record CategoryFiltersResponse(List<String> manufacturers, List<SpecFilterResponse> specs) {
}
