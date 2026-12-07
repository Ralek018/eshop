package com.ralek.e_shop.order.dto;

import com.ralek.e_shop.order.ShippingAddress;

public record ShippingAddressResponse(
        String recipientName,
        String phoneNumber,
        String addressLine,
        String city,
        String postalCode,
        String country) {

    public static ShippingAddressResponse from(ShippingAddress address){

        return new ShippingAddressResponse(address.getRecipientName(), address.getPhoneNumber(),
                address.getAddressLine(), address.getCity(), address.getPostalCode(), address.getCountry());
    }
}
