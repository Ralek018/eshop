package com.ralek.e_shop.order;

import com.ralek.e_shop.catalog.product.Product;
import com.ralek.e_shop.common.ShopUtils;
import com.ralek.e_shop.exceptions.InvalidOrderStatusException;
import com.ralek.e_shop.user.ShopUser;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user_orders")
public class UserOrder {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "user_order_seq")
    @SequenceGenerator(
            name = "user_order_seq",
            sequenceName = "user_order_seq",
            allocationSize = 50)

    @Column(name = "order_id")
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private ShopUser shopUser;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private BigDecimal totalAmount;
    private String currency;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    private Instant reservationExpiresAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderLine> lines = new ArrayList<>();

    @Embedded
    private ShippingAddress shippingAddress;

    public UserOrder() {
    }

    public UserOrder(ShopUser shopUser, Instant reservationExpiresAt,
                     ShippingAddress shippingAddress) {
        this.shopUser = shopUser;
        this.status = OrderStatus.PENDING_PAYMENT;
        this.totalAmount = BigDecimal.ZERO;
        this.currency = ShopUtils.SHOP_CURRENCY;
        this.reservationExpiresAt = reservationExpiresAt;
        this.shippingAddress = shippingAddress;

    }

    public Long getId() {
        return id;
    }

    public ShopUser getShopUser() {
        return shopUser;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getReservationExpiresAt() {
        return reservationExpiresAt;
    }


    public List<OrderLine> getLines() {
        return new ArrayList<>(lines);
    }

    public ShippingAddress getShippingAddress(){
        return shippingAddress;
    }

    public void addLine(Product product, int quantity){

        requireStatus(OrderStatus.PENDING_PAYMENT);
        var line = new OrderLine(this, product, product.getName(), product.getManufacturer(),
                product.getPrice(), quantity);
        lines.add(line);
        this.totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(quantity)));
    }

    public void removeLine(Long productId, int quantity){

        requireStatus(OrderStatus.PENDING_PAYMENT);

    }

    public void requireStatus(OrderStatus expected){

        if(this.status!=expected){
            throw new InvalidOrderStatusException("Order is [%s], expected [%s]".formatted(status, expected));
        }
    }

    public void markPaid(){

        requireStatus(OrderStatus.PENDING_PAYMENT);
        status = OrderStatus.PAID;
    }

    public void cancel(){

        requireStatus(OrderStatus.PENDING_PAYMENT);
        status = OrderStatus.CANCELLED;
    }

    public void markExpired(){

        requireStatus(OrderStatus.PENDING_PAYMENT);
        status = OrderStatus.PAYMENT_EXPIRED;
    }

    public void startProcessing(){

        requireStatus(OrderStatus.PAID);
        status = OrderStatus.PROCESSING;
    }

    public void ship(){

        requireStatus(OrderStatus.PROCESSING);
        status = OrderStatus.SHIPPED;
    }

    public void markDelivered(){

        requireStatus(OrderStatus.SHIPPED);
        status = OrderStatus.DELIVERED;
    }
}
