package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /inventory/move — поля дословно из InventoryMoveRequest (schemas/schemas.py).
 */
public record InventoryMoveRequest(
        @NotNull Long product_id,
        @NotNull Long from_warehouse_id,
        @NotNull Long from_bin_id,
        @NotNull Long to_warehouse_id,
        @NotNull Long to_bin_id,
        @NotNull Integer quantity
) {
}
