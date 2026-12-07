package com.ralek.e_shop.order;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class ShippingAddress {

    @Column(name = "shipping_recipient_name")
    private String recipientName;

    @Column(name = "shipping_phone_number")
    private String phoneNumber;

    @Column(name = "shipping_address")
    private String addressLine;

    @Column(name = "shipping_city")
    private String city;

    @Column(name = "shipping_postal_code")
    private String postalCode;

    @Column(name = "shipping_country")
    private String country;

    protected ShippingAddress() {
    }

    public ShippingAddress(String recipientName, String phoneNumber, String addressLine,
                           String city, String postalCode, String country) {
        this.recipientName = recipientName;
        this.phoneNumber = phoneNumber;
        this.addressLine = addressLine;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    @Override
    public boolean equals(Object o) {

        if (this == o) return true;
        if (!(o instanceof ShippingAddress shipAddress)) return false;
        return Objects.equals(recipientName, shipAddress.recipientName)
                && Objects.equals(phoneNumber, shipAddress.phoneNumber)
                && Objects.equals(addressLine, shipAddress.addressLine)
                && Objects.equals(city, shipAddress.city)
                && Objects.equals(postalCode, shipAddress.postalCode)
                && Objects.equals(country, shipAddress.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recipientName, phoneNumber, addressLine, city, postalCode, country);
    }

    public String getRecipientName() {
        return recipientName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public String getCity() {
        return city;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public String getCountry() {
        return country;
    }
}
