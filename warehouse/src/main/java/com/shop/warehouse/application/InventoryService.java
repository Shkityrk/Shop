package com.shop.warehouse.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.warehouse.error.BadRequestException;
import com.shop.warehouse.infrastructure.persistence.BinLocationEntity;
import com.shop.warehouse.infrastructure.persistence.BinLocationRepository;
import com.shop.warehouse.infrastructure.persistence.InventoryItemEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryItemRepository;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementRepository;
import com.shop.warehouse.infrastructure.persistence.WarehouseRepository;

/**
 * Business logic of router inventory.py: upsert add, move between bins,
 * item list, totals. Error strings verbatim from Python.
 */
@Service
public class InventoryService {

    private static final String WAREHOUSE_NOT_FOUND = "Warehouse not found";
    private static final String BIN_NOT_FOUND = "Bin not found";
    private static final String NOT_ENOUGH_IN_SOURCE = "Not enough quantity in source bin";

    private final WarehouseRepository warehouseRepository;
    private final BinLocationRepository binLocationRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public InventoryService(WarehouseRepository warehouseRepository,
                            BinLocationRepository binLocationRepository,
                            InventoryItemRepository inventoryItemRepository,
                            InventoryMovementRepository inventoryMovementRepository) {
        this.warehouseRepository = warehouseRepository;
        this.binLocationRepository = binLocationRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    /**
     * add_inventory_item: 404 if warehouse/bin missing; upsert по (product_id, bin_id)
     * (quantity +=), movement null->bin, ответ InventoryItemRead.
     */
    @Transactional
    public InventoryItemEntity add(Long productId, Long warehouseId, Long binId, int quantity) {
        warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new NotFoundException(WAREHOUSE_NOT_FOUND));
        binLocationRepository.findById(binId)
                .orElseThrow(() -> new NotFoundException(BIN_NOT_FOUND));

        InventoryItemEntity item = inventoryItemRepository.findByProductIdAndBinId(productId, binId)
                .orElse(null);
        if (item != null) {
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            item = inventoryItemRepository.save(
                    new InventoryItemEntity(productId, warehouseId, binId, quantity));
        }
        inventoryMovementRepository.save(new InventoryMovementEntity(
                productId, null, warehouseId, null, binId, quantity));
        return item;
    }

    /**
     * move_inventory: 404 if warehouse/bin missing, 400
     * Not enough quantity in source bin; decrement source, upsert target
     * (warehouse_id = to_warehouse_id), movement bin->bin, {"status": "moved"}.
     */
    @Transactional
    public void move(Long productId, Long fromWarehouseId, Long fromBinId,
                     Long toWarehouseId, Long toBinId, int quantity) {
        warehouseRepository.findById(fromWarehouseId)
                .orElseThrow(() -> new NotFoundException(WAREHOUSE_NOT_FOUND));
        warehouseRepository.findById(toWarehouseId)
                .orElseThrow(() -> new NotFoundException(WAREHOUSE_NOT_FOUND));
        binLocationRepository.findById(fromBinId)
                .orElseThrow(() -> new NotFoundException(BIN_NOT_FOUND));
        binLocationRepository.findById(toBinId)
                .orElseThrow(() -> new NotFoundException(BIN_NOT_FOUND));

        InventoryItemEntity fromItem = inventoryItemRepository
                .findByProductIdAndBinId(productId, fromBinId).orElse(null);
        if (fromItem == null || fromItem.getQuantity() < quantity) {
            throw new BadRequestException(NOT_ENOUGH_IN_SOURCE);
        }

        InventoryItemEntity toItem = inventoryItemRepository
                .findByProductIdAndBinId(productId, toBinId).orElse(null);
        if (toItem != null) {
            toItem.setQuantity(toItem.getQuantity() + quantity);
        } else {
            inventoryItemRepository.save(
                    new InventoryItemEntity(productId, toWarehouseId, toBinId, quantity));
        }

        fromItem.setQuantity(fromItem.getQuantity() - quantity);

        inventoryMovementRepository.save(new InventoryMovementEntity(
                productId, fromWarehouseId, toWarehouseId, fromBinId, toBinId, quantity));
    }

    /** list_inventory_items: optional filters product_id and/or warehouse_id. */
    public List<InventoryItemEntity> listItems(Long productId, Long warehouseId) {
        if (productId != null && warehouseId != null) {
            return inventoryItemRepository.findByProductIdAndWarehouseId(productId, warehouseId);
        }
        if (productId != null) {
            return inventoryItemRepository.findByProductId(productId);
        }
        if (warehouseId != null) {
            return inventoryItemRepository.findByWarehouseId(warehouseId);
        }
        return inventoryItemRepository.findAll();
    }

    /** get_product_total_quantity: coalesce(sum(quantity), 0). */
    public ProductTotal total(Long productId) {
        return new ProductTotal(productId, inventoryItemRepository.sumQuantityByProductId(productId));
    }

    /** get_all_products_totals: group by product_id. */
    public List<ProductTotal> totals() {
        return inventoryItemRepository.sumQuantitiesByProduct().stream()
                .map(dto -> new ProductTotal(dto.product_id(), dto.total_quantity()))
                .toList();
    }

    public record ProductTotal(long productId, long totalQuantity) {
    }
}
