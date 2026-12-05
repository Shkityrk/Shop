package com.shop.warehouse.presentation.dto;

/**
 * Форма ответов DELETE /warehouses/{id}, DELETE /storage-rules/{id},
 * DELETE /locations/bins/{bin_id} ({"status": "deleted"}) и
 * POST /inventory/move ({"status": "moved"}).
 */
public record StatusResponse(
        String status
) {
}
