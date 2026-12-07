package com.ralek.e_shop.user.dto;

import com.ralek.e_shop.user.Role;
import com.ralek.e_shop.user.ShopUser;

public record ShopUserResponse(Long id, String email, Role role, boolean enabled) {

    public static ShopUserResponse from(ShopUser user) {
        return new ShopUserResponse(user.getId(), user.getEmail(), user.getRole(), user.isEnabled());
    }
}