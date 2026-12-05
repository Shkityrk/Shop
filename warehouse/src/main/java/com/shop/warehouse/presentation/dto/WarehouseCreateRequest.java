package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /warehouses/ — поля дословно из WarehouseCreate (schemas/schemas.py):
 * name, address; working_hours необязательный.
 */
public record WarehouseCreateRequest(
        @NotNull String name,
        @NotNull String address,
        String working_hours
) {
}
