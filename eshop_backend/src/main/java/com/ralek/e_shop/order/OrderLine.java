package com.ralek.e_shop.order;

import com.ralek.e_shop.catalog.product.Product;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "order_lines")
public class OrderLine {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "order_line_seq")
    @SequenceGenerator(
            name = "order_line_seq",
            sequenceName = "order_line_seq",
            allocationSize = 50)
    @Column(name = "order_line_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private UserOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    private String productName;
    private String manufacturer;
    private BigDecimal productPrice;
    private Integer quantity;

    public OrderLine(){}

    public OrderLine(UserOrder order, Product product,
                     String productName, String manufacturer,
                     BigDecimal productPrice, Integer quantity) {
        this.order = order;
        this.product = product;
        this.productName = productName;
        this.manufacturer = manufacturer;
        this.productPrice = productPrice;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public UserOrder getOrder() {
        return order;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductName() {
        return productName;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
