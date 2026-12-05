package com.shop.warehouse.presentation.dto;

import java.util.List;

/**
 * Элемент items в ответе /wms/commit — дословно из WmsCommitResultItem
 * (schemas/schemas.py): product_id, deducted, allocations.
 */
public record WmsCommitResultItem(
        long product_id,
        long deducted,
        List<WmsAllocation> allocations
) {
}
