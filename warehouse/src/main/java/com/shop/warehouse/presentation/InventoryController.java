package com.shop.warehouse.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.warehouse.application.InventoryService;
import com.shop.warehouse.application.InventoryService.ProductTotal;
import com.shop.warehouse.infrastructure.persistence.InventoryItemEntity;
import com.shop.warehouse.presentation.dto.InventoryItemCreateRequest;
import com.shop.warehouse.presentation.dto.InventoryItemResponse;
import com.shop.warehouse.presentation.dto.InventoryMoveRequest;
import com.shop.warehouse.presentation.dto.ProductTotalQuantity;
import com.shop.warehouse.presentation.dto.StatusResponse;

/**
 * Router inventory.py, all under /warehouse.
 */
@RestController
@RequestMapping("/warehouse")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    /** POST /inventory/add -> InventoryItemRead (upsert quantity+=, movement null->bin). */
    @PostMapping("/inventory/add")
    public InventoryItemResponse add(@Valid @RequestBody InventoryItemCreateRequest request) {
        InventoryItemEntity item = service.add(request.product_id(), request.warehouse_id(),
                request.bin_id(), request.quantity());
        return new InventoryItemResponse(item.getId(), item.getProductId(),
                item.getWarehouseId(), item.getBinId(), item.getQuantity());
    }

    /** POST /inventory/move -> {"status": "moved"}; 400 if source bin lacks quantity. */
    @PostMapping("/inventory/move")
    public StatusResponse move(@Valid @RequestBody InventoryMoveRequest request) {
        service.move(request.product_id(), request.from_warehouse_id(), request.from_bin_id(),
                request.to_warehouse_id(), request.to_bin_id(), request.quantity());
        return new StatusResponse("moved");
    }

    /** GET /inventory/items?product_id=...&warehouse_id=... */
    @GetMapping("/inventory/items")
    public List<InventoryItemResponse> items(
            @RequestParam(name = "product_id", required = false) Long productId,
            @RequestParam(name = "warehouse_id", required = false) Long warehouseId) {
        return service.listItems(productId, warehouseId).stream()
                .map(item -> new InventoryItemResponse(item.getId(), item.getProductId(),
                        item.getWarehouseId(), item.getBinId(), item.getQuantity()))
                .toList();
    }

    /** GET /inventory/product/{product_id}/total -> {product_id, total_quantity}. */
    @GetMapping("/inventory/product/{product_id}/total")
    public ProductTotalQuantity productTotal(
            @PathVariable("product_id") Long productId) {
        InventoryService.ProductTotal total = service.total(productId);
        return new ProductTotalQuantity(total.productId(), total.totalQuantity());
    }

    /** GET /inventory/totals -> [{product_id, total_quantity}]. */
    @GetMapping("/inventory/totals")
    public List<ProductTotalQuantity> totals() {
        return service.totals().stream()
                .map(t -> new ProductTotalQuantity(t.productId(), t.totalQuantity()))
                .toList();
    }
}
