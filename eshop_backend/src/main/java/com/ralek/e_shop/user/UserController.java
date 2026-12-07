package com.ralek.e_shop.user;

import com.ralek.e_shop.user.dto.ChangeEmailRequest;
import com.ralek.e_shop.user.dto.ChangePasswordRequest;
import com.ralek.e_shop.user.dto.ShopUserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final ShopUserService shopUserService;

    public UserController(ShopUserService shopUserService) {
        this.shopUserService = shopUserService;
    }

    @GetMapping
    public ShopUserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return shopUserService.getUser(userId(jwt));
    }

    @PatchMapping("/email")
    public ShopUserResponse changeEmail(@AuthenticationPrincipal Jwt jwt,
                                        @Valid @RequestBody ChangeEmailRequest request) {
        return shopUserService.changeEmail(userId(jwt), request);
    }

    @PatchMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ChangePasswordRequest request) {
        shopUserService.changePassword(userId(jwt), request);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}