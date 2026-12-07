package com.ralek.e_shop.user;

import com.ralek.e_shop.user.dto.CreateUserAddressRequest;
import com.ralek.e_shop.user.dto.UpdateUserAddressRequest;
import com.ralek.e_shop.user.dto.UserAddressResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user/addresses")
public class AddressController {

    private final UserAddressService userAddressService;

    public AddressController(UserAddressService userAddressService) {
        this.userAddressService = userAddressService;
    }

    @GetMapping
    public List<UserAddressResponse> getAll(@AuthenticationPrincipal Jwt jwt) {
        return userAddressService.getAllAddressesForUser(userId(jwt));   
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAddressResponse create(@AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody CreateUserAddressRequest request) {
        return userAddressService.create(userId(jwt), request);
    }

    @PutMapping("/{addressId}")
    public UserAddressResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long addressId,
                                      @Valid @RequestBody UpdateUserAddressRequest request) {
        return userAddressService.update(userId(jwt), addressId, request);
    }

    @PatchMapping("/{addressId}/default")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void makeDefault(@AuthenticationPrincipal Jwt jwt, @PathVariable Long addressId) {
        userAddressService.setDefault(userId(jwt), addressId);
    }

    @DeleteMapping("/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long addressId) {
        userAddressService.delete(userId(jwt), addressId);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}