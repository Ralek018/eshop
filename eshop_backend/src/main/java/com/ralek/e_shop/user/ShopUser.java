package com.ralek.e_shop.user;

import com.ralek.e_shop.cart.ShoppingCart;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "shop_users")
public class ShopUser {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "shop_user_seq")
    @SequenceGenerator(
            name = "shop_user_seq",
            sequenceName = "shop_user_seq",
            allocationSize = 50)
    @Column(name = "user_id")
    private Long id;

    private String email;
    private String passwordHash;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private Role role;
    private boolean enabled;

    public ShopUser(){
    }

    public ShopUser(String email, String passwordHash, Role role, boolean enabled) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Role getRole() {
        return role;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void enable(){
        this.enabled = true;
    }

    public void disable(){
        this.enabled = false;
    }

    public void changeEmail(String email){

        this.email = email;
    }

    public void changePassword(String passwordHash){

        this.passwordHash = passwordHash;
    }
}
