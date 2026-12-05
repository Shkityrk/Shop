package com.shop.product.infrastructure.persistence;

import java.math.BigDecimal;

import com.shop.product.domain.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу product — имена колонок дословно из ProductORM
 * (product/src/infrastructure/db/models/product.py): id, name,
 * short_description, full_description, composition, weight, price, photo,
 * storage_rule_id.
 */
@Entity
@Table(name = "product")
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String shortDescription;

    private String fullDescription;

    private String composition;

    private Double weight;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    private String photo;

    private Long storageRuleId;

    protected ProductEntity() {
    }

    public ProductEntity(String name, String shortDescription, String fullDescription,
                         String composition, Double weight, BigDecimal price,
                         String photo, Long storageRuleId) {
        this.name = name;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.composition = composition;
        this.weight = weight;
        this.price = price;
        this.photo = photo;
        this.storageRuleId = storageRuleId;
    }

    public static ProductEntity from(Product product) {
        return new ProductEntity(
                product.name(),
                product.shortDescription(),
                product.fullDescription(),
                product.composition(),
                product.weight(),
                toDecimal(product.price()),
                product.photo(),
                product.storageRuleId());
    }

    public void updateFrom(Product product) {
        this.name = product.name();
        this.shortDescription = product.shortDescription();
        this.fullDescription = product.fullDescription();
        this.composition = product.composition();
        this.weight = product.weight();
        this.price = toDecimal(product.price());
        this.photo = product.photo();
        this.storageRuleId = product.storageRuleId();
    }

    /** price хранится DECIMAL(10,2) — наружу отдаётся как float, как в Python (float(db_item.price)). */
    public Product toDomain() {
        return new Product(
                id,
                name,
                shortDescription,
                fullDescription,
                composition,
                weight,
                price == null ? null : Double.valueOf(price.doubleValue()),
                photo,
                storageRuleId);
    }

    private static BigDecimal toDecimal(Double price) {
        return price == null ? null : BigDecimal.valueOf(price);
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
