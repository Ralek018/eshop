package com.ralek.e_shop.catalog.product;

import com.ralek.e_shop.catalog.dto.*;
import com.ralek.e_shop.common.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/products")
    public PageResponse<ProductResponse> getProducts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return productService.findAllForAdmin(pageable);
    }

    @GetMapping("/products/{id}")
    public ProductResponse getProduct(@PathVariable Long id) {
        return productService.findProductForAdmin(id);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody CreateProductRequest request) {
        return productService.create(request);
    }

    @PutMapping("/products/{id}")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest request) {
        return productService.update(id, request);
    }

    @PatchMapping("/products/{id}/price")
    public ProductResponse changePrice(@PathVariable Long id, @Valid @RequestBody ChangePriceRequest request) {
        return productService.changePrice(id, request);
    }

    @PatchMapping("/products/{id}/stock")
    public ProductResponse addStock(@PathVariable Long id, @Valid @RequestBody StockChangeRequest request) {
        return productService.increaseStock(id, request);
    }

    @PatchMapping("/products/{id}/activate")
    public ProductResponse activate(@PathVariable Long id) {
        return productService.activate(id);
    }

    @PatchMapping("/products/{id}/deactivate")
    public ProductResponse deactivate(@PathVariable Long id) {
        return productService.deactivate(id);
    }

    @GetMapping("/categories/{categoryId}/specifications")
    public List<SpecificationDefinition> getSpecificationDefinitions(@PathVariable Long categoryId) {
        return productService.getSpecificationDefinitions(categoryId);
    }
}