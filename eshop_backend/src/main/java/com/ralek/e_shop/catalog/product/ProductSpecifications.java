package com.ralek.e_shop.catalog.product;

import com.ralek.e_shop.catalog.SpecificationType;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class ProductSpecifications {

    private ProductSpecifications() {}

    static Specification<Product> activeAndVisible() {
        return (root, query, cb) -> cb.and(
                cb.isTrue(root.get("active")),
                cb.isTrue(root.get("category").get("visible")));
    }

    static Specification<Product> matchesWord(String word) {
        String lower = word.toLowerCase();
        String pattern = "%" + lower + "%";

        List<SpecificationType> types = Arrays.stream(SpecificationType.values())
                .filter(type -> type.name().toLowerCase().replace('_', ' ').contains(lower))
                .toList();

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), pattern),
                cb.like(cb.lower(root.get("manufacturer")), pattern),
                cb.like(cb.lower(root.get("category").get("name")), pattern),
                types.isEmpty() ? cb.disjunction() : root.get("category").get("specType").in(types));
    }


    static Specification<Product> activeInCategories(List<Long> categoryIds) {
        return (root, query, cb) -> cb.and(
                cb.isTrue(root.get("active")),
                root.get("category").get("id").in(categoryIds));
    }

    static Specification<Product> priceAtLeast(BigDecimal min) {
        return min == null ? null
                : (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    static Specification<Product> priceAtMost(BigDecimal max) {
        return max == null ? null
                : (root, query, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    static Specification<Product> manufacturerIn(List<String> manufacturers) {
        return manufacturers == null || manufacturers.isEmpty() ? null
                : (root, query, cb) -> root.get("manufacturer").in(manufacturers);
    }

    static Specification<Product> inStock(Boolean onlyInStock) {
        return !Boolean.TRUE.equals(onlyInStock) ? null
                : (root, query, cb) -> cb.greaterThan(root.get("stockQuantity"), 0);
    }

    static Specification<Product> specIn(String key, List<String> values) {
        return values == null || values.isEmpty() ? null
                : (root, query, cb) -> cb.function("jsonb_extract_path_text", String.class,
                root.get("specifications"), cb.literal(key)).in(values);
    }
}
