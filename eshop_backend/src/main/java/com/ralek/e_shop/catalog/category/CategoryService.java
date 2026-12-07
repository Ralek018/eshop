package com.ralek.e_shop.catalog.category;
import com.ralek.e_shop.catalog.FilterValidator;
import com.ralek.e_shop.catalog.SpecificationType;
import com.ralek.e_shop.catalog.product.ProductRepository;
import com.ralek.e_shop.catalog.dto.CategoryRequest;
import com.ralek.e_shop.catalog.dto.CategoryResponse;
import com.ralek.e_shop.catalog.dto.UpdateCategoryRequest;
import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.exceptions.ConflictException;
import com.ralek.e_shop.exceptions.InvalidRequestException;
import com.ralek.e_shop.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final FilterValidator filterValidator;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository, FilterValidator filterValidator) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.filterValidator = filterValidator;
    }

    public List<CategoryResponse> getVisibleCategories() {

        return categoryRepository.findVisible()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> getVisibleSubCategories(Long parentId) {

        var list = parentId == null ? categoryRepository.findAllByParentNullAndVisibleTrue()
                : categoryRepository.findAllByParentIdAndVisibleTrue(parentId);
        return list.stream()
                .map(this::toResponse)
                .toList();
    }

    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }


    public List<CategoryResponse> adminGetSubCategories(Long parentId) {

        var list = parentId == null ? categoryRepository.findAllByParentNull()
                : categoryRepository.findAllByParentId(parentId);
        return list.stream()
                .map(this::toResponse)
                .toList();
    }


    @Transactional
    public CategoryResponse create(CategoryRequest request) {

        Long parentId = request.parentId();
        Category parent = parentId == null ? null : getCategoryOrThrow(parentId);

        if (parentId != null && productRepository.existsByCategoryId(parentId)) {
            throw new ConflictException("Category " + parent.getName() + " already has products!");
        }

        String trimmed = ShopUtils.normalize(request.name());
        nameAvailableOrThrow(parentId,trimmed);
        filterValidator.validateTypeOrThrow(request.specType());


        Category category = new Category(parent,trimmed,request.specType(),true);
        Category saved = categoryRepository.save(category);
        return toResponse(saved);
    }


    @Transactional
    public CategoryResponse update(Long id, UpdateCategoryRequest request) {

        var category = getCategoryOrThrow(id);
        var parentId = category.getParent() == null ? null : category.getParent().getId();
        String trimmed = ShopUtils.normalize(request.name());
        nameAvailableOrThrow(parentId,category.getId(),trimmed);

        category.updateName(trimmed);
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse activate(Long id){

        var category = getCategoryOrThrow(id);
        category.activate();
        categoryRepository.refreshVisibility(id);
        return toResponse(getCategoryOrThrow(id));
    }

    @Transactional
    public CategoryResponse deactivate(Long id){

        var category = getCategoryOrThrow(id);
        category.deactivate();
        categoryRepository.refreshVisibility(id);
        return toResponse(getCategoryOrThrow(id));
    }


    public boolean isNameAvailable(Long parentId, String name, Long excludedId) {

        String trimmed = ShopUtils.normalize(name);
        List<Category> list = parentId == null ? categoryRepository.findAllByParentNull()
                : categoryRepository.findAllByParentId(parentId);

        return list.stream()
                .filter(c -> !c.getId().equals(excludedId))
                .noneMatch(c -> c.getName().equalsIgnoreCase(trimmed));
    }

    private CategoryResponse toResponse(Category category){

        Long parentId = category.getParent() == null ? null : category.getParent().getId();

        return new CategoryResponse(category.getId(),parentId,category.getName(),
                category.getType(), category.isActive(), category.isVisible());
    }


    private void nameAvailableOrThrow(Long parentId, String name){

        if(parentId == null) {
            if (categoryRepository.existsByParentNullAndNameIgnoreCase(name)) {
                throw new ConflictException("Category " + name + " is already a top level category");
            }
        }else if(categoryRepository.existsByParentIdAndNameIgnoreCase(parentId,name)){
            throw new ConflictException("Category " + name + " already exists");
        }
    }

    private void nameAvailableOrThrow(Long parentId, Long id, String name){

        if(parentId == null) {
            if(categoryRepository.existsByParentNullAndNameIgnoreCaseAndIdNot(name,id)){
                throw new ConflictException("Category " + name + " already exists");
            }
        }else if(categoryRepository.existsByParentIdAndNameIgnoreCaseAndIdNot(parentId,name,id)){
            throw new ConflictException("Category " + name + " already exists");
        }
    }

    private Category getCategoryOrThrow(Long id){

        return categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Category " + id + " not found"));
    }



}
