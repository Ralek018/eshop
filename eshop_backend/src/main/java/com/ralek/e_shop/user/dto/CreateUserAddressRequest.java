package com.ralek.e_shop.user.dto;

import com.ralek.e_shop.user.AddressLabel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserAddressRequest(

        @NotNull AddressLabel label,
        @NotBlank @Size(max = 70) String firstName,
        @NotBlank @Size(max = 70) String lastName,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{7,15}$") String phoneNumber,
        @NotBlank @Size(max = 255) String addressLine,
        @NotBlank @Size(max = 100) String city,
        @NotBlank @Size(min = 3, max = 20) String postalCode,
        @NotBlank @Size(max = 100) String country,
        boolean defaultAddress
) {
}
