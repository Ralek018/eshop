package com.ralek.e_shop.catalog.category;

import com.ralek.e_shop.catalog.SpecificationType;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(
            strategy = GenerationType.SEQUENCE,
            generator = "category_seq")
    @SequenceGenerator(
            name = "category_seq",
            sequenceName = "category_seq",
            allocationSize = 50)
    @Column(name = "category_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;

    @Column(name = "spec_type")
    @Enumerated(EnumType.STRING)
    private SpecificationType specType;

    private String name;
    private boolean active;

    @Column(name = "visible")
    private boolean visible;


    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public Category(){}

    public Category(Category parent, String name, SpecificationType specType, boolean active) {
        this.parent = parent;
        this.name = name;
        this.specType = specType;
        this.active = active;
        this.visible = active && (parent == null || parent.isVisible());
    }

    public void updateName(String name) {
        this.name = name;
    }

    public void updateVisibility(boolean parentVisible) {
        this.visible = this.active && parentVisible;
    }

    public void activate(){
        this.active = true;
    }

    public void deactivate(){
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isVisible() { return visible; }

    public boolean isTopLevel() {return this.parent == null; }

    public SpecificationType getType(){
        return this.specType;
    }

    public Category getParent(){ return parent; }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
