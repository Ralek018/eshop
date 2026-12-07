package com.ralek.e_shop.user;

import com.ralek.e_shop.common.ShopUtils;
import jakarta.persistence.*;

@Entity
@Table(name = "user_addresses")
public class UserAddress {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "user_address_seq")

    @SequenceGenerator(
            name = "user_address_seq",
            sequenceName = "user_address_seq",
            allocationSize = 50)

    @Column(name = "address_id")
    private Long id;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false)

    @JoinColumn(name = "user_id", nullable = false)
    private ShopUser user;

    @Enumerated(EnumType.STRING)
    private AddressLabel label;

    private String firstName;
    private String lastName;

    private String phoneNumber;
    private String addressLine;
    private String city;
    private String postalCode;
    private String country;
    private boolean defaultAddress;

    public UserAddress(){}

    public UserAddress(ShopUser user, AddressLabel label, String firstName, String lastName,
                       String phoneNumber, String addressLine, String city,
                       String postalCode, String country, boolean defaultAddress) {
        this.user = user;
        this.label = label;
        this.firstName = ShopUtils.normalize(firstName);
        this.lastName = ShopUtils.normalize(lastName);
        this.phoneNumber = ShopUtils.normalize(phoneNumber);
        this.addressLine = ShopUtils.normalize(addressLine);
        this.city = ShopUtils.normalize(city);
        this.postalCode = ShopUtils.removeWhiteSpace(postalCode);
        this.country = ShopUtils.normalize(country);
        this.defaultAddress = defaultAddress;
    }

    public Long getId() {
        return id;
    }

    public ShopUser getUser() {
        return user;
    }

    public AddressLabel getLabel() {
        return label;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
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

    public boolean isDefaultAddress() {
        return defaultAddress;
    }

    public void changeDefault(boolean value){

        this.defaultAddress = value;
    }

    public void updateDetails(AddressLabel label, String firstName, String lastName,
                              String phoneNumber, String addressLine, String city,
                              String postalCode, String country){

        this.label = label;
        this.firstName = ShopUtils.normalize(firstName);
        this.lastName = ShopUtils.normalize(lastName);
        this.phoneNumber = ShopUtils.normalize(phoneNumber);
        this.addressLine = ShopUtils.normalize(addressLine);
        this.city = ShopUtils.normalize(city);
        this.postalCode = ShopUtils.removeWhiteSpace(postalCode);
        this.country = ShopUtils.normalize(country);
    }
}
