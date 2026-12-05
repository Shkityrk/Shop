package com.shop.warehouse.presentation.dto;

/**
 * Форма склада — дословно из WarehouseRead (schemas/schemas.py).
 */
public record WarehouseResponse(
        long id,
        String name,
        String address,
        String working_hours
) {
}
