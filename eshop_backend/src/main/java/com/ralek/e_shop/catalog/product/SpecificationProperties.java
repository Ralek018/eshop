package com.ralek.e_shop.catalog.product;

import com.ralek.e_shop.catalog.SpecificationType;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties(prefix = "eshop")
public record SpecificationProperties(Map<SpecificationType, List<SpecificationDefinition>> filters) {

}
