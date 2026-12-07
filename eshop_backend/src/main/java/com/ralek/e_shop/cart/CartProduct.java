package com.ralek.e_shop.cart;

import com.ralek.e_shop.catalog.product.Product;
import jakarta.persistence.*;

@Entity
@Table(name = "cart_products")
public class CartProduct {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "cart_product_seq")

    @SequenceGenerator(
            name = "cart_product_seq",
            sequenceName = "cart_product_seq",
            allocationSize = 50)

    @Column(name = "cart_product_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cart_id", nullable = false)
    private ShoppingCart cart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private Integer quantity;

    public CartProduct(){}

    public CartProduct(ShoppingCart cart,
                       Product product, Integer quantity) {
        this.cart = cart;
        this.product = product;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public ShoppingCart getCart() {
        return cart;
    }

    public Product getProduct() {
        return product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    void changeQuantity(int amount){

        if(amount <= 0) {
            throw new IllegalArgumentException("Invalid value for setting a new quantity - %d"
                    .formatted(amount));
        }

        this.quantity = amount;
    }

    void increaseQuantity(int amount) {

        if(amount <= 0) {
            throw new IllegalArgumentException("Invalid value for increasing quantity - %d"
                    .formatted(amount));
        }

        this.quantity += amount;
    }

}
