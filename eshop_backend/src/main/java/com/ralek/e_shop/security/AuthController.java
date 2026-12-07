package com.ralek.e_shop.security;

import com.ralek.e_shop.user.ShopUser;
import com.ralek.e_shop.user.ShopUserService;
import com.ralek.e_shop.user.dto.ShopUserRequest;
import com.ralek.e_shop.user.dto.ShopUserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final ShopUserService shopUserService;
    private final TokenService tokenService;

    public AuthController(AuthenticationManager authenticationManager, ShopUserService shopUserService,
                          TokenService tokenService) {
        this.authenticationManager = authenticationManager;
        this.shopUserService = shopUserService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ShopUserResponse register(@Valid @RequestBody ShopUserRequest request) {
        return shopUserService.register(request);
    }

    @PostMapping("/login")
    public ResponseEntity<ShopUserResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));

        ShopUser user = ((ShopUserDetails) authentication.getPrincipal()).getUser();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokenService.createAccessCookie(user).toString())
                .body(ShopUserResponse.from(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, tokenService.clearAccessCookie().toString())
                .build();
    }
}