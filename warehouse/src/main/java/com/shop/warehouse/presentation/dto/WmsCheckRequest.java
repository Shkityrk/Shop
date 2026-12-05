package com.shop.warehouse.presentation.dto;

import java.util.List;

import jakarta.validation.constraints.NotNull;

/**
 * Тело POST /wms/check и /wms/commit — дословно из WmsCheckRequest (schemas/schemas.py).
 */
public record WmsCheckRequest(
        @NotNull List<WmsItemRequest> items
) {
}
