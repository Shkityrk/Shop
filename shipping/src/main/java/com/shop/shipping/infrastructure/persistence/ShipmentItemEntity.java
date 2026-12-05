package com.shop.shipping.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу shipment_items — колонки дословно из ShipmentItemORM
 * (Python db/models/shipment.py): id, shipment_id (FK CASCADE), product_id, quantity.
 */
@Entity
@Table(name = "shipment_items")
public class ShipmentItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shipment_id", nullable = false)
    private ShipmentEntity shipment;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private int quantity;

    protected ShipmentItemEntity() {
    }

    public ShipmentItemEntity(Long productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    void setShipment(ShipmentEntity shipment) {
        this.shipment = shipment;
    }

    public Long getId() {
        return id;
    }

    public ShipmentEntity getShipment() {
        return shipment;
    }

    public Long getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}
