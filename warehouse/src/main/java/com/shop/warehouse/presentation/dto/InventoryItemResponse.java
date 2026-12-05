package com.shop.warehouse.presentation.dto;

/**
 * Форма позиции остатка — дословно из InventoryItemRead (schemas/schemas.py).
 */
public record InventoryItemResponse(
        long id,
        long product_id,
        long warehouse_id,
        long bin_id,
        int quantity
) {
}
