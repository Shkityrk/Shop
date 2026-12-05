package com.shop.warehouse.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу storage_rules — колонки дословно из StorageRuleORM
 * (Python db/models/storage_rule.py): id, name (UNIQUE NOT NULL), description,
 * is_hazardous, is_oversized, temp_min, temp_max.
 */
@Entity
@Table(name = "storage_rules")
public class StorageRuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(name = "is_hazardous", nullable = false)
    private boolean isHazardous;

    @Column(name = "is_oversized", nullable = false)
    private boolean isOversized;

    @Column(name = "temp_min")
    private Double tempMin;

    @Column(name = "temp_max")
    private Double tempMax;

    protected StorageRuleEntity() {
    }

    public StorageRuleEntity(String name, String description, boolean isHazardous,
                             boolean isOversized, Double tempMin, Double tempMax) {
        this.name = name;
        this.description = description;
        this.isHazardous = isHazardous;
        this.isOversized = isOversized;
        this.tempMin = tempMin;
        this.tempMax = tempMax;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isHazardous() {
        return isHazardous;
    }

    public boolean isOversized() {
        return isOversized;
    }

    public Double getTempMin() {
        return tempMin;
    }

    public Double getTempMax() {
        return tempMax;
    }
}
