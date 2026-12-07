package com.ralek.e_shop.user.dto;

import com.ralek.e_shop.user.AddressLabel;

public record UserAddressResponse(
        Long id, Long userId, AddressLabel label,
        String firstName, String lastName,
        String phoneNumber, String addressLine,
        String city, String postalCode,
        String country, boolean defaultAddress
) {
}
