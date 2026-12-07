package com.ralek.e_shop.catalog.category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {


    @Query("select c from Category c where c.visible = true order by c.id asc")
    List<Category> findVisible();

    @Query(value = """
        WITH RECURSIVE subtree AS (
            SELECT category_id
            FROM categories
            WHERE category_id = :startId AND visible = true

            UNION ALL

            SELECT c.category_id
            FROM categories c
            JOIN subtree s ON c.parent_id = s.category_id
            WHERE c.visible = true
        )
        SELECT category_id FROM subtree
        """, nativeQuery = true)
    List<Long> findVisibleSubCategoriesIds(@Param("startId") Long startId);

    List<Category> findAllByOrderByNameAsc();
    List<Category> findAllByParentId(Long parentId);
    List<Category> findAllByParentIdAndVisibleTrue(Long parentId);
    List<Category> findAllByParentNull();
    List<Category> findAllByParentNullAndVisibleTrue();

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
        WITH RECURSIVE tree AS (
            SELECT c.category_id,
                   c.active AND COALESCE(p.visible, true) AS new_visible
            FROM categories c
            LEFT JOIN categories p ON p.category_id = c.parent_id
            WHERE c.category_id = :startId

            UNION ALL

            SELECT ch.category_id,
                   ch.active AND t.new_visible
            FROM categories ch
            JOIN tree t ON ch.parent_id = t.category_id
        )
        UPDATE categories c
        SET visible = t.new_visible,
            updated_at = now()
        FROM tree t
        WHERE c.category_id = t.category_id
          AND c.visible <> t.new_visible
        """, nativeQuery = true)
    int refreshVisibility(@Param("startId") Long startId);

    boolean existsByParentNullAndNameIgnoreCase(String name);
    boolean existsByParentNullAndNameIgnoreCaseAndIdNot(String name, Long id);
    boolean existsByParentIdAndNameIgnoreCase(Long parentId, String name);
    boolean existsByParentIdAndNameIgnoreCaseAndIdNot(Long parentId, String name, Long id);
    boolean existsByParentVisible(boolean parentVisible);
    boolean existsByParentId(Long id);

    Long parent(Category parent);
}
