package com.ralek.e_shop.cart;

import com.ralek.e_shop.catalog.product.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartRepository extends JpaRepository<ShoppingCart, Long> {

    Optional<ShoppingCart> findByShopUserId(Long userId);

    @Query("""
    select cart
    from ShoppingCart cart
    left join fetch cart.lines cp
    left join fetch cp.product p
    left join fetch p.category
    where cart.id = :userId
    """)
    Optional<ShoppingCart> findCartWithProductsById(@Param("userId") Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select cart from ShoppingCart cart where cart.id = :userId")
    Optional<ShoppingCart> findByIdForUpdate(@Param("userId") Long userId);

    @Modifying
    @Query(value = "insert into shopping_carts (user_id) values (:userId) on conflict do nothing", nativeQuery = true)
    void createIfMissing(@Param("userId") Long userId);

    @Query("select cp.product.id from CartProduct cp where cp.cart.id = :userId")
    List<Long> findProductIds(@Param("userId") Long userId);

}
