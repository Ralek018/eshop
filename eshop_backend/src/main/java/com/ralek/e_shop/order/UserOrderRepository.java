package com.ralek.e_shop.order;

import com.ralek.e_shop.cart.ShoppingCart;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface UserOrderRepository extends JpaRepository<UserOrder, Long> {

    Page<UserOrder> findAllByShopUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Optional<UserOrder> findByIdAndShopUserId(Long id, Long userId);

    @Query("""
           select o
           from UserOrder o
           left join fetch o.lines lines
           left join fetch lines.product
           where o.id = :orderId and o.shopUser.id = :userId
           """)
    Optional<UserOrder> findOrderByIdAndUserIdWithLines(@Param("orderId")Long orderId, @Param("userId")Long userId);

    @Query("""
           select o
           from UserOrder o
           left join fetch o.lines lines
           left join fetch lines.product
           where o.status = :status and o.reservationExpiresAt < :instant
           """)
    List<UserOrder> findByStatusAndBeforeExpiration(@Param("status") OrderStatus status,
                                                    @Param("instant") Instant instant);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from UserOrder o where o.id = :orderId and o.shopUser.id = :userId")
    Optional<UserOrder> findByIdAndShopUserIdForUpdate(@Param("orderId")Long orderId, @Param("userId")Long userId);

    @Query("select line.product.id from OrderLine line where line.order.id = :orderId")
    List<Long> findProductIds(@Param("orderId")Long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from UserOrder o where o.status = :status and o.reservationExpiresAt < :instant")
    List<UserOrder> findByStatusAndInstantForUpdate(@Param("status")OrderStatus status,
                                                        @Param("instant")Instant instant);



}
