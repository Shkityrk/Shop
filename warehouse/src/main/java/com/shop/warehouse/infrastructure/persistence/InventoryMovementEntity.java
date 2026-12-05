package com.shop.warehouse.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу inventory_movements — колонки дословно из
 * InventoryMovementORM (Python db/models/inventory.py): id, product_id,
 * from/to_warehouse_id и from/to_bin_id (FK nullable), quantity NOT NULL.
 */
@Entity
@Table(name = "inventory_movements")
public class InventoryMovementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "from_warehouse_id")
    private Long fromWarehouseId;

    @Column(name = "to_warehouse_id")
    private Long toWarehouseId;

    @Column(name = "from_bin_id")
    private Long fromBinId;

    @Column(name = "to_bin_id")
    private Long toBinId;

    @Column(nullable = false)
    private int quantity;

    protected InventoryMovementEntity() {
    }

    public InventoryMovementEntity(Long productId, Long fromWarehouseId, Long toWarehouseId,
                                   Long fromBinId, Long toBinId, int quantity) {
        this.productId = productId;
        this.fromWarehouseId = fromWarehouseId;
        this.toWarehouseId = toWarehouseId;
        this.fromBinId = fromBinId;
        this.toBinId = toBinId;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public Long getFromWarehouseId() {
        return fromWarehouseId;
    }

    public Long getToWarehouseId() {
        return toWarehouseId;
    }

    public Long getFromBinId() {
        return fromBinId;
    }

    public Long getToBinId() {
        return toBinId;
    }

    public int getQuantity() {
        return quantity;
    }
}
