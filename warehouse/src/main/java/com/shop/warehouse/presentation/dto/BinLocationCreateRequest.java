package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /locations/bins — поля дословно из BinLocationCreate (schemas/schemas.py).
 * product_id + quantity — опциональное наполнение полки при создании
 * (inventory_item + movement «receipt» в одной транзакции).
 */
public record BinLocationCreateRequest(
        @NotNull Long warehouse_id,
        @NotNull String zone,
        @NotNull String aisle,
        @NotNull String rack,
        @NotNull String bin_code,
        Long storage_rule_id,
        Long product_id,
        Integer quantity
) {
}
