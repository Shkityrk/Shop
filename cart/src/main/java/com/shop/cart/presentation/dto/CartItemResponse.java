package com.shop.cart.presentation.dto;

/**
 * Форма позиции корзины — дословно из schemas.CartItem
 * (cart/src/schemas/schemas.py): id, product_id, quantity, user_id.
 */
public record CartItemResponse(
        long id,
        long product_id,
        int quantity,
        long user_id
) {
}
