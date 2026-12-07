package com.ralek.e_shop.cart;

import com.ralek.e_shop.catalog.product.Product;
import com.ralek.e_shop.user.ShopUser;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "shopping_carts")
public class ShoppingCart {

    @Id
    @Column(name = "user_id")
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private ShopUser shopUser;

    @OneToMany(
            fetch = FetchType.LAZY,
            mappedBy = "cart",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<CartProduct> lines = new ArrayList<>();

    public ShoppingCart() {
    }

    public ShoppingCart(ShopUser shopUser) {
        this.shopUser = shopUser;
    }

    public Long getId() {
        return id;
    }

    public ShopUser getShopUser() {
        return shopUser;
    }

    public List<CartProduct> getLines() {
        return new ArrayList<>(lines);
    }

    public void addCartProduct(Product product, int quantity) {

        Objects.requireNonNull(product);
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        lines.stream()
                .filter(line -> line.getProduct().getId().equals(product.getId()))
                .findFirst()
                .ifPresentOrElse(
                        line -> line.increaseQuantity(quantity),
                        () -> lines.add(new CartProduct(this, product, quantity)));
    }

    public void updateQuantity(CartProduct cp, int quantity) {

        Objects.requireNonNull(cp);
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive");

        if(!lines.contains(cp)) throw new IllegalArgumentException("No such product with id: [%d] found in this cart"
                .formatted(cp.getProduct().getId()));
        cp.changeQuantity(quantity);
    }

    public void removeCartProduct(CartProduct cp) {

        Objects.requireNonNull(cp);

        if (!lines.remove(cp)) throw new IllegalArgumentException("No such product with id: [%d] found in this cart"
                .formatted(cp.getProduct().getId()));

    }

    int quantityOf(Long productId) {

        return lines.stream()
                .filter(line -> line.getProduct().getId().equals(productId))
                .mapToInt(CartProduct::getQuantity)
                .sum();
    }

    public void clearCart(){

        lines.clear();
    }

}
