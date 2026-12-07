package com.ralek.e_shop.catalog.product;

import com.ralek.e_shop.catalog.category.Category;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "product_seq")
    @SequenceGenerator(
            name = "product_seq",
            sequenceName = "product_seq",
            allocationSize = 50)
    @Column(name = "product_id")
    private Long id;

    @Version
    private Long version;

    private BigDecimal price;
    private String name;
    private String manufacturer;
    private Integer stockQuantity;
    private boolean active;

    @ManyToOne(
            fetch = FetchType.LAZY,
            optional = false)
    @JoinColumn(
            name = "category_id",
            nullable = false)
    private Category category;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Object> specifications;

    private String description;
    private String imageUrl;

    public Product(){}

    public Product(String name, String manufacturer, BigDecimal price,
                   Integer stockQuantity, boolean active, Category category,
                   Map<String,Object> specifications, String description, String imageUrl) {
        this.price = price;
        this.name = name;
        this.manufacturer = manufacturer;
        this.stockQuantity = stockQuantity;
        this.active = active;
        this.category = category;
        this.specifications = new HashMap<>(specifications);
        this.description = description;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public Category getCategory() {
        return category;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getDescription() {
        return description;
    }

    public Instant getUpdatedAt(){
        return updatedAt;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Map<String,Object> getSpecifications(){

        return new HashMap<>(specifications);
    }

    public void updateDetails(String name, String manufacturer, String description, String imageUrl,
                              Category category, Map<String,Object> specifications){
        this.name = name;
        this.manufacturer = manufacturer;
        this.description = description;
        this.imageUrl = imageUrl;
        this.category = category;
        this.specifications = new HashMap<>(specifications);
    }

    public void increaseStock(int quantity) {

        if(quantity <= 0){
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.stockQuantity+=quantity;
    }

    public void decreaseStock(int quantity) {

        int max = stockQuantity;

        if(max - quantity <0){
            throw new IllegalArgumentException("Quantity must be lower from %d"
                    .formatted(max));
        }

        if(quantity <= 0){
            throw new IllegalArgumentException("Quantity must be positive");
        }

        this.stockQuantity-=quantity;
    }

    public void changePrice(BigDecimal newPrice) {

        if(newPrice.compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("New price must be positive");
        }

        this.price = newPrice;
    }

    public void activate(){
        this.active = true;
    }

    public void deactivate(){
        this.active = false;
    }

}
