package com.shop.shipping.presentation.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /shipping/ — поля дословно из ShipmentCreate (schemas/schemas.py):
 * order_id, user_id, address, courier_id (nullable), items.
 */
public record ShipmentCreateRequest(
        @NotNull Long order_id,
        @NotNull Long user_id,
        @NotNull String address,
        Long courier_id,
        @NotNull List<ShipmentItemRequest> items
) {
}
