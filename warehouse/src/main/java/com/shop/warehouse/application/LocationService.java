package com.shop.warehouse.application;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.warehouse.infrastructure.persistence.BinLocationEntity;
import com.shop.warehouse.infrastructure.persistence.BinLocationRepository;
import com.shop.warehouse.infrastructure.persistence.InventoryItemEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryItemRepository;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementEntity;
import com.shop.warehouse.infrastructure.persistence.InventoryMovementRepository;
import com.shop.warehouse.infrastructure.persistence.WarehouseRepository;

/**
 * Business logic of router locations.py.
 */
@Service
public class LocationService {

    private static final String WAREHOUSE_NOT_FOUND = "Warehouse not found";
    private static final String BIN_NOT_FOUND = "Bin not found";

    private final WarehouseRepository warehouseRepository;
    private final BinLocationRepository binLocationRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public LocationService(WarehouseRepository warehouseRepository,
                           BinLocationRepository binLocationRepository,
                           InventoryItemRepository inventoryItemRepository,
                           InventoryMovementRepository inventoryMovementRepository) {
        this.warehouseRepository = warehouseRepository;
        this.binLocationRepository = binLocationRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    /**
     * create_bin_location: 404 if warehouse missing; bin is saved first
     * (IDENTITY insert gives id for FK), then when product_id+quantity>0
     * the same transaction writes inventory_item and receipt movement
     * (null -> warehouse/bin).
     */
    @Transactional
    public CreatedBin createBin(Long warehouseId, String zone, String aisle, String rack,
                                String binCode, Long storageRuleId, Long productId, Integer quantity) {
        warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new NotFoundException(WAREHOUSE_NOT_FOUND));

        BinLocationEntity binLocation = binLocationRepository
                .save(new BinLocationEntity(warehouseId, zone, aisle, rack, binCode, storageRuleId));

        Long product = null;
        Integer qty = null;
        if (productId != null && quantity != null && quantity > 0) {
            inventoryItemRepository.save(
                    new InventoryItemEntity(productId, warehouseId, binLocation.getId(), quantity));

            inventoryMovementRepository.save(new InventoryMovementEntity(
                    productId, null, warehouseId, null, binLocation.getId(), quantity));

            product = productId;
            qty = quantity;
        }
        return new CreatedBin(binLocation, product, qty);
    }

    /** list_bin_locations: bins optionally filtered by warehouse, each with its single inventory item. */
    public List<BinView> listBins(Long warehouseId) {
        List<BinLocationEntity> bins = warehouseId == null
                ? binLocationRepository.findAll()
                : binLocationRepository.findByWarehouseId(warehouseId);
        return bins.stream().map(this::toView).toList();
    }

    /** delete_bin_location: 404 if bin missing. */
    @Transactional
    public void deleteBin(Long binId) {
        BinLocationEntity binLocation = binLocationRepository.findById(binId)
                .orElseThrow(() -> new NotFoundException(BIN_NOT_FOUND));
        binLocationRepository.delete(binLocation);
    }

    private BinView toView(BinLocationEntity bin) {
        return inventoryItemRepository.findFirstByBinIdOrderByIdAsc(bin.getId())
                .map(item -> new BinView(bin, item.getProductId(), item.getQuantity()))
                .orElseGet(() -> new BinView(bin, null, null));
    }

    /** bin + product info for BinLocationRead. */
    public record CreatedBin(BinLocationEntity bin, Long productId, Integer quantity) {
    }

    public record BinView(BinLocationEntity bin, Long productId, Integer quantity) {
    }
}
