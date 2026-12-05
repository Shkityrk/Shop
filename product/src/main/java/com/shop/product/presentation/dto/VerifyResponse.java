package com.shop.product.presentation.dto;

/**
 * Форма ответа GET /product/verify/{name} — дословно из product_service.py
 * (verify_product): {exists, id, name}.
 */
public record VerifyResponse(
        boolean exists,
        Long id,
        String name
) {
}
