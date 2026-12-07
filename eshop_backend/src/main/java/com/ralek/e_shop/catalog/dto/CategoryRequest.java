package com.ralek.e_shop.catalog.dto;

import com.ralek.e_shop.catalog.SpecificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(Long parentId,
                              @NotBlank @Size(max = 100)
                              @Pattern(regexp =  "[a-zA-Z0-9 ,+&'()./-]+") String name,
                              @NotNull SpecificationType specType) { }
