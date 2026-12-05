package com.shop.product.domain;

/**
 * Доменная модель продукта — эквивалент dataclass Product
 * (product/src/domain/models/product.py). storage_rule_id входит в неё
 * с самого начала (часть багфикса storage_rule_id).
 */
public record Product(
        Long id,
        String name,
        String shortDescription,
        String fullDescription,
        String composition,
        Double weight,
        Double price,
        String photo,
        Long storageRuleId
) {
}
