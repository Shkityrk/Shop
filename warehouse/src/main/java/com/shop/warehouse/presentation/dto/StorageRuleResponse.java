package com.shop.warehouse.presentation.dto;

/**
 * Форма правила хранения — дословно из StorageRuleRead (schemas/schemas.py).
 */
public record StorageRuleResponse(
        long id,
        String name,
        String description,
        boolean is_hazardous,
        boolean is_oversized,
        Double temp_min,
        Double temp_max
) {
}
