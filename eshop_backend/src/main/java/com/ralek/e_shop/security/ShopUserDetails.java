package com.ralek.e_shop.security;

import com.ralek.e_shop.user.ShopUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class ShopUserDetails implements UserDetails {

    private final ShopUser user;

    public ShopUserDetails(ShopUser user) {
        this.user = user;
    }

    public ShopUser getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(user.getRole().name()));   
    }

    @Override
    public String getPassword() {
        return user.getPasswordHash();
    }

    @Override
    public String getUsername() {
        return user.getEmail();      
    }

    @Override
    public boolean isEnabled() {
        return user.isEnabled();     
    }
}