package com.nulvora.nulvora.product.entity;

import com.nulvora.nulvora.category.entity.Category;
import com.nulvora.nulvora.common.entity.BaseEntity;
import com.nulvora.nulvora.productAttribute.entity.ProductAttribute;
import com.nulvora.nulvora.productKeywords.entity.ProductKeyword;
import com.nulvora.nulvora.productVariant.entity.ProductVariant;
import com.nulvora.nulvora.promotionProduct.entity.PromotionProduct;
import com.nulvora.nulvora.review.entity.Review;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private String imageUrl;

    private int totalSales;

    private boolean active = true;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,  orphanRemoval = true)
    private List<ProductVariant> productVariants = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,  orphanRemoval = true)
    private List<ProductAttribute> productAttributes = new ArrayList<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL,  orphanRemoval = true)
    private List<ProductKeyword> productKeywords = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    private List<Review> reviews = new ArrayList<>();

    @OneToOne
    private PromotionProduct promotionProduct;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    public void addProductAttribute(ProductAttribute attribute) {
        productAttributes.add(attribute);
        attribute.setProduct(this);
    }

    public void addProductKeyword(ProductKeyword productKeyword){
        productKeywords.add(productKeyword);
        productKeyword.setProduct(this);
    }




}
