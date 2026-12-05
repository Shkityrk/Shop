package com.shop.warehouse.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.warehouse.application.WarehouseService;
import com.shop.warehouse.infrastructure.persistence.WarehouseEntity;
import com.shop.warehouse.presentation.dto.StatusResponse;
import com.shop.warehouse.presentation.dto.WarehouseCreateRequest;
import com.shop.warehouse.presentation.dto.WarehouseResponse;

/**
 * Router warehouses.py: CRUD складов, все под /warehouse.
 * POST возвращает 200 (FastAPI default status_code), DELETE -> {"status": "deleted"}.
 */
@RestController
@RequestMapping("/warehouse")
public class WarehouseController {

    private final WarehouseService service;

    public WarehouseController(WarehouseService service) {
        this.service = service;
    }

    /** POST /warehouses/ -> WarehouseRead. */
    @PostMapping({"/warehouses", "/warehouses/"})
    public WarehouseResponse create(@Valid @RequestBody WarehouseCreateRequest request) {
        WarehouseEntity warehouse = service.createWarehouse(
                request.name(), request.address(), request.working_hours());
        return toResponse(warehouse);
    }

    /** GET /warehouses/ -> list of WarehouseRead. */
    @GetMapping({"/warehouses", "/warehouses/"})
    public List<WarehouseResponse> list() {
        return service.listWarehouses().stream().map(this::toResponse).toList();
    }

    /** GET /warehouses/{warehouse_id} -> WarehouseRead; 404 if missing. */
    @GetMapping({"/warehouses/{warehouse_id}", "/warehouses/{warehouse_id}/"})
    public WarehouseResponse get(@PathVariable("warehouse_id") Long warehouseId) {
        return toResponse(service.getWarehouse(warehouseId));
    }

    /** DELETE /warehouses/{warehouse_id} -> {"status": "deleted"}; 404 if missing. */
    @DeleteMapping("/warehouses/{warehouse_id}")
    public StatusResponse delete(@PathVariable("warehouse_id") Long warehouseId) {
        service.deleteWarehouse(warehouseId);
        return new StatusResponse("deleted");
    }

    private WarehouseResponse toResponse(WarehouseEntity warehouse) {
        return new WarehouseResponse(warehouse.getId(), warehouse.getName(),
                warehouse.getAddress(), warehouse.getWorkingHours());
    }
}
