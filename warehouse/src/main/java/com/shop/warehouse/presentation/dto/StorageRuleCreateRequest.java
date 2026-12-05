package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /storage-rules/ — поля дословно из StorageRuleCreate (schemas/schemas.py):
 * name обязательный; is_hazardous/is_oversized по умолчанию false;
 * description/temp_min/temp_max необязательные.
 */
public record StorageRuleCreateRequest(
        @NotNull String name,
        String description,
        Boolean is_hazardous,
        Boolean is_oversized,
        Double temp_min,
        Double temp_max
) {
}
