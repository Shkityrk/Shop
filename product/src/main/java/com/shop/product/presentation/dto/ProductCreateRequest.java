package com.shop.product.presentation.dto;

import jakarta.validation.constraints.NotNull;

/**
 * Тело запроса POST /product/add и PUT /product/update/{id} — поля дословно
 * из schemas.ProductCreate (product/src/schemas/schemas.py): name,
 * short_description, full_description, composition, weight, price, photo,
 * storage_rule_id (необязательный Long — багфикс: раньше терялся).
 *
 * В Python pydantic требовал только наличие значения (не пустоту строки):
 * строки принимались и пустыми, поэтому строки — @NotNull, не @NotBlank.
 * Сообщения @NotNull на weight/price — новые (в Python это был код 422 pydantic).
 */
public record ProductCreateRequest(
        @NotNull String name,
        @NotNull String short_description,
        @NotNull String full_description,
        @NotNull String composition,
        @NotNull(message = "Field is required") Double weight,
        @NotNull(message = "Field is required") Double price,
        @NotNull String photo,
        Long storage_rule_id
) {
}
