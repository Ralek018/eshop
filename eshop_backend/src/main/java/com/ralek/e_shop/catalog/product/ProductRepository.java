package com.ralek.e_shop.catalog.product;

import jakarta.persistence.LockModeType;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {


    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Specification<Product> specification, @NonNull Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p where p.active = true and p.category.visible = true")
    Page<Product> findAllVisible(Pageable pageable);

    @EntityGraph(attributePaths = "category")
    Page<Product> findAllByActiveTrueAndCategoryVisibleTrueAndCategoryId(Long categoryId, Pageable pageable);

    @EntityGraph(attributePaths = "category")
    @Query("select p from Product p where p.active = true and p.category.id in :ids")
    Page<Product> loadAllSubcategoriesWithProducts(@Param("ids") List<Long> ids, Pageable pageable);


    @EntityGraph(attributePaths = "category")
    @Query("""
            select p from Product p
            where p.active = true and p.category.id = :categoryId and p.category.visible = true
            and lower(p.manufacturer) = lower(:manufacturer)""")
    Page<Product> findAllVisibleByBrand(@Param("categoryId") Long categoryId,
                                        @Param("manufacturer") String manufacturer,
                                        Pageable pageable);

    @EntityGraph(attributePaths = "category")
    List<Product> findByNameAndActiveTrueAndCategoryVisibleTrue(String name);

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByIdAndActiveTrueAndCategoryVisibleTrue(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id in :ids order by p.id")
    List<Product> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

    @Query("""
    select distinct p.manufacturer from Product p
    where p.active = true and p.category.id in :ids
    order by p.manufacturer
    """)
    List<String> findManufacturers(@Param("ids") List<Long> ids);

    @Query(value = """
    select distinct e.key, e.value
    from products p
    cross join lateral jsonb_each_text(p.specifications) e
    where p.active = true and p.category_id = :categoryId
    """, nativeQuery = true)
    List<Object[]> findSpecValues(@Param("categoryId") Long categoryId);


    boolean existsByCategoryId(Long id);
    boolean existsByCategoryIdAndManufacturerIgnoreCaseAndNameIgnoreCase(Long categoryId,
                                                                         String manufacturer, String name);
    boolean existsByCategoryIdAndManufacturerIgnoreCaseAndNameIgnoreCaseAndIdNot(Long categoryId, String manufacturer,
                                                                                 String name, Long id);
}
