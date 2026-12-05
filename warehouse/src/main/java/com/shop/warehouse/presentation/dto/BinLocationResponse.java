package com.shop.warehouse.presentation.dto;

/**
 * Форма ячейки — дословно из BinLocationRead (schemas/schemas.py):
 * bin + информация о товаре на полке (product_id/quantity, null если пусто).
 */
public record BinLocationResponse(
        long id,
        long warehouse_id,
        String zone,
        String aisle,
        String rack,
        String bin_code,
        Long storage_rule_id,
        Long product_id,
        Integer quantity
) {
}
