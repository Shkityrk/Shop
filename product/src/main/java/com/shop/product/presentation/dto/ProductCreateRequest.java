package com.shop.product.presentation.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело запроса POST /product/add и PUT /product/update/{id} — поля дословно
 * из schemas.ProductCreate (product/src/schemas/schemas.py): name,
 * short_description, full_description, composition, weight, price, photo,
 * storage_rule_id (необязательный Long — багфикс: раньше терялся).
 */
public record ProductCreateRequest(
        @NotBlank String name,
        @NotBlank String short_description,
        @NotBlank String full_description,
        @NotBlank String composition,
        double weight,
        double price,
        @NotBlank String photo,
        Long storage_rule_id
) {
}
