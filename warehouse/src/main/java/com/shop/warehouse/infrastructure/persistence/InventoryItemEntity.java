package com.shop.warehouse.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу inventory_items — колонки дословно из InventoryItemORM
 * (Python db/models/inventory.py): id, product_id (без FK — logical reference
 * на продукт сервиса product), warehouse_id и bin_id (FK, ON DELETE CASCADE),
 * quantity (NOT NULL DEFAULT 0).
 */
@Entity
@Table(name = "inventory_items")
public class InventoryItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "warehouse_id", nullable = false)
    private Long warehouseId;

    @Column(name = "bin_id", nullable = false)
    private Long binId;

    @Column(nullable = false)
    private int quantity;

    protected InventoryItemEntity() {
    }

    public InventoryItemEntity(Long productId, Long warehouseId, Long binId, int quantity) {
        this.productId = productId;
        this.warehouseId = warehouseId;
        this.binId = binId;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public Long getBinId() {
        return binId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
