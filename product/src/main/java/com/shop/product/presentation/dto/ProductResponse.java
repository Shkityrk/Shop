package com.shop.product.presentation.dto;

/**
 * Форма товара — дословно из domain.Product (product/src/domain/models/product.py):
 * id, name, short_description, full_description, composition, weight, price,
 * photo + storage_rule_id (багфикс: поле теперь возвращается).
 */
public record ProductResponse(
        long id,
        String name,
        String short_description,
        String full_description,
        String composition,
        double weight,
        double price,
        String photo,
        Long storage_rule_id
) {
}
