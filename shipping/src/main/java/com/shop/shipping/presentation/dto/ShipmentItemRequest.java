package com.shop.shipping.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Элемент items в теле POST /shipping/ — дословно из ShipmentItemCreate
 * (schemas/schemas.py): product_id, quantity.
 */
public record ShipmentItemRequest(
        @NotNull Long product_id,
        @NotNull Integer quantity
) {
}
