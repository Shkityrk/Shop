package com.shop.warehouse.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу bin_locations — колонки дословно из BinLocationORM
 * (Python db/models/location.py): id, warehouse_id (FK, ON DELETE CASCADE),
 * zone, aisle, rack, bin_code, storage_rule_id (FK nullable).
 */
@Entity
@Table(name = "bin_locations")
public class BinLocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(nullable = false)
    private String zone;

    @Column(nullable = false)
    private String aisle;

    @Column(nullable = false)
    private String rack;

    @Column(name = "bin_code", nullable = false)
    private String binCode;

    @Column(name = "storage_rule_id")
    private Long storageRuleId;

    protected BinLocationEntity() {
    }

    public BinLocationEntity(Long warehouseId, String zone, String aisle, String rack,
                             String binCode, Long storageRuleId) {
        this.warehouseId = warehouseId;
        this.zone = zone;
        this.aisle = aisle;
        this.rack = rack;
        this.binCode = binCode;
        this.storageRuleId = storageRuleId;
    }

    public Long getId() {
        return id;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public String getZone() {
        return zone;
    }

    public String getAisle() {
        return aisle;
    }

    public String getRack() {
        return rack;
    }

    public String getBinCode() {
        return binCode;
    }

    public Long getStorageRuleId() {
        return storageRuleId;
    }
}
