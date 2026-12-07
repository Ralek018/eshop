package com.ralek.e_shop.catalog.dto;

import com.ralek.e_shop.catalog.SpecificationType;

public record CategoryResponse(Long id, Long parentId, String name,
                               SpecificationType type, boolean active, boolean visible) { }
