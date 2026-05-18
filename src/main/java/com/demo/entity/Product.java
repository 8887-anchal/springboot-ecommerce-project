package com.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * FIX: Removed @NamedQuery("Product.findByActiveTrue") — it conflicts with
 * Spring Data's auto-generated query for findByActiveTrue(Pageable).
 * Spring Boot 3 treats the NamedQuery as the implementation and it has no
 * Pageable support, causing a startup exception.
 */
@Entity
@Table(name = "products",
       indexes = {
           @Index(name = "idx_product_name",     columnList = "name"),
           @Index(name = "idx_product_category", columnList = "category_id")
       })
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 200)
    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @NotNull
    @DecimalMin("0.01")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Min(0)
    @Column(name = "stock_quantity", nullable = false)
    @Builder.Default
    private Integer stockQuantity = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "created_by")
    private Long createdBy;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Review> reviews = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();

    public void reduceStock(int quantity) {
        if (this.stockQuantity < quantity)
            throw new IllegalStateException("Insufficient stock for product: " + name);
        this.stockQuantity -= quantity;
    }

    @Transient
    public Double getAverageRating() {
        return reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
    }
}