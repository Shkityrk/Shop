package com.shop.shipping.presentation.dto;

/**
 * Элемент items в ответах shipping — дословно из ShipmentItemRead
 * (schemas/schemas.py): id, product_id, quantity.
 */
public record ShipmentItemResponse(
        long id,
        long product_id,
        int quantity
) {
}
