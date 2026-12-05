package com.shop.warehouse.presentation.dto;

import java.util.List;

/**
 * Ответ POST /wms/check — дословно из WmsCheckResponse (schemas/schemas.py):
 * {ok, shortages}.
 */
public record WmsCheckResponse(
        boolean ok,
        List<WmsShortage> shortages
) {
}
