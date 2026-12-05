package com.shop.shipping.presentation.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело PATCH /shipping/{tracking_code}/status — дословно из ShipmentStatusUpdate
 * (schemas/schemas.py): status (обязательный), courier_id (nullable).
 */
public record ShipmentStatusUpdateRequest(
        @NotBlank String status,
        Long courier_id
) {
}
