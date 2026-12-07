package com.ralek.e_shop.catalog.product;


import com.ralek.e_shop.catalog.category.CategoryService;
import com.ralek.e_shop.catalog.dto.CategoryFiltersResponse;
import com.ralek.e_shop.catalog.dto.ProductResponse;
import com.ralek.e_shop.common.PageResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping(path = "/api/products")
    public PageResponse<ProductResponse> getProducts(
            @PageableDefault(size = 9, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ){

        return productService.findAllVisible(pageable);
    }

    @GetMapping("/api/categories/{categoryId}/products")
    public PageResponse<ProductResponse> getCategoryProducts(
            @PathVariable Long categoryId,
            @ModelAttribute ProductFilter filter,
            @RequestParam MultiValueMap<String, String> params,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return productService.findProductsInSubCategories(categoryId, filter, readSpecFilters(params), pageable);
    }

    @GetMapping(path = "/api/products/{productId}")
    public ProductResponse getProduct(@PathVariable Long productId){

        return productService.findProductById(productId);
    }

    @GetMapping("/api/categories/{categoryId}/filters")
    public CategoryFiltersResponse getCategoryFilters(@PathVariable Long categoryId) {
        return productService.getCategoryFilters(categoryId);
    }

    private static Map<String, List<String>> readSpecFilters(MultiValueMap<String, String> params) {
        Map<String, List<String>> specs = new HashMap<>();
        params.forEach((name, values) -> {
            if (name.startsWith("spec.")) specs.put(name.substring("spec.".length()), values);
        });
        return specs;
    }

    @GetMapping("/api/products/search")
    public PageResponse<ProductResponse> searchProducts(
            @RequestParam String q,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return productService.search(q, pageable);
    }

}
