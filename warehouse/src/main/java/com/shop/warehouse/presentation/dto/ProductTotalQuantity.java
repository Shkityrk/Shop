package com.shop.warehouse.presentation.dto;

/**
 * Форма ответов GET /inventory/product/{id}/total и GET /inventory/totals —
 * дословно из ProductTotalQuantity (schemas/schemas.py).
 *
 * Поля-обёртки Long: JPQL constructor expression (sum в репозитории)
 * передаёт Long, а наружу Jackson отдаёт числа так же, как pydantic.
 */
public record ProductTotalQuantity(
        Long product_id,
        Long total_quantity
) {
}
