package com.shop.product.presentation.dto;

/**
 * Форма ответа GET /product/info/{id} — дословно из product_service.py
 * (info_product): {"product": {...}}.
 */
public record ProductInfoResponse(
        ProductResponse product
) {
}
