package com.shop.warehouse.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Элемент items в теле POST /wms/check и /wms/commit — дословно из WmsItem
 * (schemas/schemas.py): product_id, quantity.
 */
public record WmsItemRequest(
        @NotNull Long product_id,
        @NotNull Integer quantity
) {
}
