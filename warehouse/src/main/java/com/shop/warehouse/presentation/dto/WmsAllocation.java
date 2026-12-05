package com.shop.warehouse.presentation.dto;

/**
 * Элемент allocations в ответе /wms/commit — дословно из WmsAllocation
 * (schemas/schemas.py): warehouse_id, bin_id, deducted.
 */
public record WmsAllocation(
        long warehouse_id,
        long bin_id,
        long deducted
) {
}
