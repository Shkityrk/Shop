package com.shop.shipping.infrastructure.persistence;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу shipments — колонки дословно из ShipmentORM
 * (Python db/models/shipment.py): id, order_id, user_id, address (TEXT),
 * tracking_code (UNIQUE, индекс), status (default "created"), courier_id
 * (nullable, индекс), created_at/updated_at (utcnow, onupdate).
 *
 * items — EAGER-коллекция, чтобы как в Python лениво подгружать items в каждом
 * ответе (list/get/create/patch возвращают ShipmentRead вместе с items).
 */
@Entity
@Table(name = "shipments")
public class ShipmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, columnDefinition = "text")
    private String address;

    @Column(name = "tracking_code", nullable = false, unique = true)
    private String trackingCode;

    @Column(nullable = false)
    private String status;

    @Column(name = "courier_id")
    private Long courierId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "shipment", fetch = FetchType.EAGER,
            cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ShipmentItemEntity> items = new ArrayList<>();

    protected ShipmentEntity() {
    }

    public ShipmentEntity(Long orderId, Long userId, String address,
                          String trackingCode, String status, Long courierId) {
        this.orderId = orderId;
        this.userId = userId;
        this.address = address;
        this.trackingCode = trackingCode;
        this.status = status;
        this.courierId = courierId;
    }

    public void addItems(List<ShipmentItemEntity> items) {
        this.items.addAll(items);
        items.forEach(item -> item.setShipment(this));
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (status == null) {
            status = "created";
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now(ZoneOffset.UTC);
    }

    public Long getId() {
        return id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getAddress() {
        return address;
    }

    public String getTrackingCode() {
        return trackingCode;
    }

    public String getStatus() {
        return status;
    }

    public Long getCourierId() {
        return courierId;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCourierId(Long courierId) {
        this.courierId = courierId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<ShipmentItemEntity> getItems() {
        return items;
    }
}
