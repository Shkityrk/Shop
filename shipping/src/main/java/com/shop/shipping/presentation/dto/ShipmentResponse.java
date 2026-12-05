package com.shop.shipping.presentation.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.shop.shipping.infrastructure.persistence.ShipmentEntity;

/**
 * Форма ответов shipping — дословно из ShipmentRead (schemas/schemas.py):
 * id, order_id, user_id, address, tracking_code, status, courier_id,
 * created_at, updated_at, items. created_at/updated_at — datetime в Python,
 * LocalDateTime в Java (naive UTC, как datetime.utcnow в Python).
 */
public record ShipmentResponse(
        long id,
        long order_id,
        long user_id,
        String address,
        String tracking_code,
        String status,
        Long courier_id,
        LocalDateTime created_at,
        LocalDateTime updated_at,
        List<ShipmentItemResponse> items
) {
    public static ShipmentResponse from(ShipmentEntity shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getOrderId(),
                shipment.getUserId(),
                shipment.getAddress(),
                shipment.getTrackingCode(),
                shipment.getStatus(),
                shipment.getCourierId(),
                shipment.getCreatedAt(),
                shipment.getUpdatedAt(),
                shipment.getItems().stream()
                        .map(item -> new ShipmentItemResponse(
                                item.getId(), item.getProductId(), item.getQuantity()))
                        .toList()
        );
    }
}
