package com.shop.warehouse.application;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.warehouse.domain.StockAllocator;
import com.shop.warehouse.domain.StockAllocator.Allocation;
import com.shop.warehouse.domain.StockAllocator.AllocationResult;
import com.shop.warehouse.domain.StockAllocator.StockRow;
import com.shop.warehouse.error.BadRequestException;
import com.shop.warehouse.infrastructure.persistence.InventoryItemEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryItemRepository;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementRepository;
import com.shop.warehouse.presentation.dto.WmsCheckRequest;
import com.shop.warehouse.presentation.dto.WmsCheckResponse;
import com.shop.warehouse.presentation.dto.WmsCommitResponse;
import com.shop.warehouse.presentation.dto.WmsCommitResultItem;
import com.shop.warehouse.presentation.dto.WmsAllocation;
import com.shop.warehouse.presentation.dto.WmsShortage;
import com.shop.warehouse.presentation.dto.WmsItemRequest;

/**
 * Logic of router wms.py: availability check (SUM without locks) and
 * transactional commit of deductions.
 *
 * Transactional semantics of commit (port 1:1 from Python):
 *
 * 1. Pre-check: SUM(quantity) per product WITHOUT locks - if any item is short,
 *    return {ok:false, shortages, items:[]} with HTTP 200, nothing deducted.
 * 2. Pre-check passed - single transaction for the whole commit: per item
 *    SELECT ... FOR UPDATE of the product rows (PESSIMISTIC_WRITE,
 *    ORDER BY quantity DESC), greedy allocation by StockAllocator from the
 *    fullest bins, each partial deduction writes a movement bin->null.
 * 3. Shortage in the middle of allocation (race between pre-check and lock):
 *    BadRequestException - @Transactional rolls back ALL deductions and
 *    movements, handler returns 400 "Not enough stock for product {id}".
 */
@Service
public class WmsService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public WmsService(InventoryItemRepository inventoryItemRepository,
                      InventoryMovementRepository inventoryMovementRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    /** check_availability: {ok, shortages}, SUM without locks. */
    public WmsCheckResponse check(List<WmsItemRequest> items) {
        List<WmsShortage> shortages = new ArrayList<>();
        for (WmsItemRequest item : items) {
            long total = inventoryItemRepository.sumQuantityByProductId(item.product_id());
            if (total < item.quantity()) {
                shortages.add(new WmsShortage(item.product_id(), item.quantity(), total));
            }
        }
        return new WmsCheckResponse(shortages.isEmpty(), shortages);
    }

    @Transactional
    public WmsCommitResponse commit(WmsCheckRequest request) {
        List<WmsShortage> shortages = new ArrayList<>();
        for (WmsItemRequest item : request.items()) {
            long total = inventoryItemRepository.sumQuantityByProductId(item.product_id());
            if (total < item.quantity()) {
                shortages.add(new WmsShortage(item.product_id(), item.quantity(), total));
            }
        }
        if (!shortages.isEmpty()) {
            return new WmsCommitResponse(false, shortages, List.of());
        }

        List<WmsCommitResultItem> resultItems = new ArrayList<>();
        for (WmsItemRequest item : request.items()) {
            List<InventoryItemEntity> rows = inventoryItemRepository
                    .lockRowsByProductIdOrderByQuantityDesc(item.product_id());

            List<StockRow> stock = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                InventoryItemEntity row = rows.get(i);
                stock.add(new StockRow(i, row.getWarehouseId(), row.getBinId(), row.getQuantity()));
            }

            AllocationResult result = StockAllocator.allocate(stock, item.quantity());
            if (!result.fullyCovered(item.quantity())) {
                throw new BadRequestException("Not enough stock for product " + item.product_id());
            }

            for (Allocation a : result.allocations()) {
                InventoryItemEntity row = rows.get(a.sourceIndex());
                row.setQuantity(row.getQuantity() - (int) a.deducted());
                inventoryMovementRepository.save(new InventoryMovementEntity(
                        item.product_id(), row.getWarehouseId(), null, row.getBinId(), null,
                        (int) a.deducted()));
            }

            resultItems.add(new WmsCommitResultItem(item.product_id(), item.quantity(),
                    result.allocations().stream()
                            .map(a -> new WmsAllocation(a.warehouseId(), a.binId(), a.deducted()))
                            .toList()));
        }
        return new WmsCommitResponse(true, List.of(), resultItems);
    }
}
