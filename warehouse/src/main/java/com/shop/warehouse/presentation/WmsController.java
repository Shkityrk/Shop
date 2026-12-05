package com.shop.warehouse.presentation;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.warehouse.application.WmsService;
import com.shop.warehouse.presentation.dto.WmsCheckRequest;
import com.shop.warehouse.presentation.dto.WmsCheckResponse;
import com.shop.warehouse.presentation.dto.WmsCommitResponse;

/**
 * Router wms.py, all under /warehouse: availability check (SUM без блокировок)
 * и транзакционный commit списаний. Оба возвращают HTTP 200 в обоих исходах.
 */
@RestController
@RequestMapping("/warehouse")
public class WmsController {

    private final WmsService service;

    public WmsController(WmsService service) {
        this.service = service;
    }

    /** POST /wms/check -> {ok, shortages:[{product_id, requested, available}]}. */
    @PostMapping("/wms/check")
    public WmsCheckResponse check(@Valid @RequestBody WmsCheckRequest request) {
        return service.check(request.items());
    }

    /**
     * POST /wms/commit: нехватка при пред-проверке -> HTTP 200 {ok:false, shortages, items:[]};
     * успех -> {ok:true, shortages:[], items:[{product_id, deducted, allocations}]}.
     * Нехватка посреди транзакции -> 400 "Not enough stock for product {id}".
     */
    @PostMapping("/wms/commit")
    public WmsCommitResponse commit(@Valid @RequestBody WmsCheckRequest request) {
        return service.commit(request);
    }
}
