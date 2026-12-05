package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /inventory/add — поля дословно из InventoryItemCreate (schemas/schemas.py).
 */
public record InventoryItemCreateRequest(
        @NotNull Long product_id,
        @NotNull Long warehouse_id,
        @NotNull Long bin_id,
        @NotNull Integer quantity
) {
}
