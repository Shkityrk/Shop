package com.shop.warehouse.presentation.dto;

import java.util.List;

/**
 * Ответ POST /wms/commit — дословно из WmsCommitResponse (schemas/schemas.py):
 * нехватка при пред-проверке → {ok:false, shortages, items:[]} с HTTP 200;
 * успех → {ok:true, shortages:[], items:[...]}.
 */
public record WmsCommitResponse(
        boolean ok,
        List<WmsShortage> shortages,
        List<WmsCommitResultItem> items
) {
}
