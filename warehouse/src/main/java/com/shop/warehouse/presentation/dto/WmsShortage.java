package com.shop.warehouse.presentation.dto;

/**
 * Элемент shortages — дословно из WmsShortage (schemas/schemas.py):
 * product_id, requested, available.
 */
public record WmsShortage(
        long product_id,
        long requested,
        long available
) {
}
