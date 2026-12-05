package com.shop.warehouse.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.warehouse.application.LocationService;
import com.shop.warehouse.application.LocationService.BinView;
import com.shop.warehouse.infrastructure.persistence.BinLocationEntity;
import com.shop.warehouse.presentation.dto.BinLocationCreateRequest;
import com.shop.warehouse.presentation.dto.BinLocationResponse;
import com.shop.warehouse.presentation.dto.StatusResponse;

/**
 * Router locations.py, all under /warehouse.
 */
@RestController
@RequestMapping("/warehouse")
public class LocationController {

    private final LocationService service;

    public LocationController(LocationService service) {
        this.service = service;
    }

    /** POST /locations/bins: 404 if warehouse missing; optional product + receipt movement in one tx. */
    @PostMapping("/locations/bins")
    public BinLocationResponse createBin(@Valid @RequestBody BinLocationCreateRequest request) {
        LocationService.CreatedBin created = service.createBin(
                request.warehouse_id(), request.zone(), request.aisle(), request.rack(),
                request.bin_code(), request.storage_rule_id(),
                request.product_id(), request.quantity());
        BinLocationEntity bin = created.bin();
        return new BinLocationResponse(
                bin.getId(), bin.getWarehouseId(), bin.getZone(), bin.getAisle(),
                bin.getRack(), bin.getBinCode(), bin.getStorageRuleId(),
                created.productId(), created.quantity());
    }

    /** GET /locations/bins?warehouse_id=... */
    @GetMapping("/locations/bins")
    public List<BinLocationResponse> listBins(
            @RequestParam(name = "warehouse_id", required = false) Long warehouseId) {
        return service.listBins(warehouseId).stream()
                .map(v -> {
                    BinLocationEntity bin = v.bin();
                    return new BinLocationResponse(
                            bin.getId(), bin.getWarehouseId(), bin.getZone(),
                            bin.getAisle(), bin.getRack(), bin.getBinCode(),
                            bin.getStorageRuleId(), v.productId(), v.quantity());
                })
                .toList();
    }

    /** DELETE /locations/bins/{bin_id}: 404 if bin missing; DB cascade removes items. */
    @DeleteMapping("/locations/bins/{bin_id}")
    public StatusResponse deleteBin(@PathVariable("bin_id") Long binId) {
        service.deleteBin(binId);
        return new StatusResponse("deleted");
    }

}
