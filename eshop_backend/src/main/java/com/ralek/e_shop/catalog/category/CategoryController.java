package com.ralek.e_shop.catalog.category;

import com.ralek.e_shop.catalog.dto.CategoryResponse;
import com.ralek.e_shop.catalog.dto.ProductResponse;
import com.ralek.e_shop.catalog.product.ProductService;
import com.ralek.e_shop.common.PageResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ProductService productService;

    public CategoryController(CategoryService categoryService, ProductService productService) {
        this.categoryService = categoryService;
        this.productService = productService;
    }

    @GetMapping()
    List<CategoryResponse> getVisibleCategories(){

        return categoryService.getVisibleCategories();
    }



}
