package com.ralek.e_shop.catalog.product;

import com.ralek.e_shop.catalog.FilterValidator;
import com.ralek.e_shop.catalog.category.Category;
import com.ralek.e_shop.catalog.category.CategoryRepository;
import com.ralek.e_shop.catalog.dto.*;
import com.ralek.e_shop.common.PageResponse;
import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.InvalidRequestException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.ralek.e_shop.catalog.product.ProductSpecifications.*;

import java.math.BigDecimal;
import java.util.*;


@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SpecificationProperties specificationsProperties;
    private final FilterValidator filterValidator;


    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          SpecificationProperties specificationsProperties, FilterValidator filterValidator) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.specificationsProperties = specificationsProperties;
        this.filterValidator = filterValidator;
    }

    public PageResponse<ProductResponse> findAllVisible(Pageable pageable){

        Page<Product> products = productRepository.findAllVisible(pageable);
        return PageResponse.from(products.map(this::toResponse));
    }

    public PageResponse<ProductResponse> findAllForCategory(Long categoryId, Pageable pageable){

        Page<Product> products =
                productRepository.findAllByActiveTrueAndCategoryVisibleTrueAndCategoryId(categoryId,pageable);
        return PageResponse.from(products.map(this::toResponse));
    }

    public ProductResponse findProductById(Long id){

        Product p = findVisibleProductOrThrow(id);
        return toResponse(p);
    }

    public PageResponse<ProductResponse> search(String query, Pageable pageable) {

        Pageable pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));

        Specification<Product> spec = activeAndVisible();
        for (String word : query.trim().split("\\s+")) {
            if (!word.isBlank()) spec = spec.and(matchesWord(word));
        }

        return PageResponse.from(productRepository.findAll(spec, pageRequest).map(this::toResponse));
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request){

        Category requestCategory = getCategoryOrThrow(request.categoryId());

        if (categoryRepository.existsByParentId(requestCategory.getId())) {
            throw new ConflictException("Products can only be added to categories without subcategories");
        }

        String manufacturer = request.manufacturer().trim().replaceAll("\\s+"," ");
        String name = request.name().trim().replaceAll("\\s+"," ");

        if(productRepository.existsByCategoryIdAndManufacturerIgnoreCaseAndNameIgnoreCase
                (requestCategory.getId(),manufacturer,name)){
            throw new ConflictException(
                    ("Manufacturer: %s already already has product named %s in category %s")
                    .formatted(manufacturer, name, requestCategory.getName()));
        }

        filterValidator.validateOrThrow(requestCategory.getType(), request.specifications());

        Product p = new Product(name, manufacturer, request.price(), request.stockQuantity(),
                true, requestCategory, request.specifications(), request.description(), request.imageUrl());
        Product saved = productRepository.save(p);

        return toResponse(saved);
    }

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request){

        Product requestProduct = getProductOrThrow(id);

        Category requestCategory = getCategoryOrThrow(request.categoryId());

        if(categoryRepository.existsByParentId(requestCategory.getId())){
            throw new ConflictException("Category %s has subcategories".formatted(requestCategory.getName()));
        }

        String name = ShopUtils.normalize(request.name());
        String manufacturer = ShopUtils.normalize(request.manufacturer());

        if(productRepository.existsByCategoryIdAndManufacturerIgnoreCaseAndNameIgnoreCaseAndIdNot(
                requestCategory.getId(),manufacturer,name,id)){
            throw new ConflictException("%s already has a product named '%s' in %s"
                    .formatted(manufacturer, name, requestCategory.getName()));
        }

        filterValidator.validateOrThrow(requestCategory.getType(),request.specifications());

        requestProduct.updateDetails(name,manufacturer,request.description(),
                request.imageUrl(),requestCategory,request.specifications());
        return toResponse(requestProduct);
    }

    @Transactional
    public ProductResponse increaseStock(Long id, StockChangeRequest request){

        int quantity = request.quantity();

        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        Product p = getProductOrThrow(id);
        p.increaseStock(quantity);
        return toResponse(p);
    }

    @Transactional
    public ProductResponse changePrice(Long id, ChangePriceRequest request){

        BigDecimal newPrice = request.price();

        if (newPrice.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("New price must be positive");
        }

        Product p = getProductOrThrow(id);
        p.changePrice(newPrice);
        return toResponse(p);
    }

    @Transactional
    public ProductResponse activate(Long id){

        Product p = getProductOrThrow(id);
        p.activate();
        return toResponse(p);
    }

    @Transactional
    public ProductResponse deactivate(Long id){

        Product p = getProductOrThrow(id);
        p.deactivate();
        return toResponse(p);
    }

    public PageResponse<ProductResponse> findProductsInSubCategories(Long parentId,
                                                                     ProductFilter filter,
                                                                     Map<String,List<String>> specFilters,
                                                                     Pageable pageable){

        List<Long> ids = categoryRepository.findVisibleSubCategoriesIds(parentId);
        if (ids.isEmpty()) throw new ResourceNotFoundException("Category %d not found".formatted(parentId));


        Specification<Product> spec = activeInCategories(ids)
                .and(priceAtLeast(filter.minPrice()))
                .and(priceAtMost(filter.maxPrice()))
                .and(manufacturerIn(filter.brand()))
                .and(inStock(filter.inStock()));

        if (!specFilters.isEmpty()) {
            for (Map.Entry<String, List<String>> entry : specFilters.entrySet()) {
                spec = spec.and(specIn(entry.getKey(), entry.getValue()));
            }
        }

        Pageable pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));

        Page<Product> products = productRepository.findAll(spec, pageRequest);

        return PageResponse.from(products.map(this::toResponse));
    }


    public CategoryFiltersResponse getCategoryFilters(Long categoryId) {
        List<Long> ids = categoryRepository.findVisibleSubCategoriesIds(categoryId);
        if (ids.isEmpty()) throw new ResourceNotFoundException("Category %d not found".formatted(categoryId));

        List<String> manufacturers = productRepository.findManufacturers(ids);

        Map<String, List<String>> valuesByKey = new HashMap<>();
        for (Object[] row : productRepository.findSpecValues(categoryId)) {
            valuesByKey.computeIfAbsent((String) row[0], k -> new ArrayList<>()).add((String) row[1]);
        }

        List<SpecFilterResponse> specs = new ArrayList<>();
        for (SpecificationDefinition def : getDefinitions(categoryId)) {
            List<String> values = valuesByKey.get(def.key());
            if (values == null) continue;
            if (def.kind() == SpecificationKind.NUMBER) {
                values.sort(Comparator.comparing(BigDecimal::new));   
            } else {
                Collections.sort(values);
            }
            specs.add(new SpecFilterResponse(def.key(), def.kind(), def.unit(), values));
        }
        return new CategoryFiltersResponse(manufacturers, specs);
    }

    private List<SpecificationDefinition> getDefinitions(Long categoryId) {
        Category category = getCategoryOrThrow(categoryId);
        return specificationsProperties.filters().getOrDefault(category.getType(), List.of());
    }

    public PageResponse<ProductResponse> findAllForAdmin(Pageable pageable) {
        Pageable pageRequest = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                pageable.getSort().and(Sort.by("id")));
        return PageResponse.from(productRepository.findAll(pageRequest).map(this::toResponse));
    }

    public ProductResponse findProductForAdmin(Long id) {
        return toResponse(getProductOrThrow(id));
    }

    public List<SpecificationDefinition> getSpecificationDefinitions(Long categoryId) {
        return getDefinitions(categoryId);
    }

    private Category getCategoryOrThrow(Long categoryId){

        return categoryRepository.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException("No such category with id:[%d] exists".formatted(categoryId)));
    }

    private Product getProductOrThrow(Long productId){

        return productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("No such Product with id:[%d] exists".formatted(productId)));
    }

    private Product findVisibleProductOrThrow(Long id){

        return productRepository.findByIdAndActiveTrueAndCategoryVisibleTrue(id).orElseThrow(() ->
                new ResourceNotFoundException("Product: " + id + " not found"));
    }

    private ProductResponse toResponse(Product product) {

        return new ProductResponse(product.getId(), product.getName(), product.getManufacturer(),
                product.getDescription(), product.getPrice(), product.getStockQuantity(), product.getImageUrl(),
                product.getCategory().getId(), product.getSpecifications(), product.isActive());
    }
}
