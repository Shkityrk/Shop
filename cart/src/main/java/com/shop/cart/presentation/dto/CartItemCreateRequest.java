package com.shop.cart.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело запроса POST /cart/add и PUT /cart/update/{item_id} — поля дословно
 * из schemas.CartItemCreate (cart/src/schemas/schemas.py): product_id, quantity.
 *
 * В Python (pydantic) product_id обязателен, quantity необязателен и по
 * умолчанию равен 1 — потому quantity без @NotNull, а значение по умолчанию
 * подставляет контроллер.
 */
public record CartItemCreateRequest(
        @NotNull(message = "Field is required") Integer product_id,
        Integer quantity
) {
}
