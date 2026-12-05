package com.shop.warehouse.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.shop.warehouse.presentation.dto.ProductTotalQuantity;

/**
 * Repository of inventory_items — queries of routers inventory.py and wms.py.
 */
public interface InventoryItemRepository extends JpaRepository<InventoryItemEntity, Long> {

    /** upsert-поиск по (product_id, bin_id) в /inventory/add и /inventory/move. */
    Optional<InventoryItemEntity> findByProductIdAndBinId(Long productId, Long binId);

    /** Эквивалент GET /inventory/items?product_id=... */
    List<InventoryItemEntity> findByProductId(Long productId);

    /** Эквивалент GET /inventory/items?warehouse_id=... */
    List<InventoryItemEntity> findByWarehouseId(Long warehouseId);

    /** Эквивалент GET /inventory/items с обоими фильтрами. */
    List<InventoryItemEntity> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    /** Эквивалент .filter(bin_id == b.id).first() в list_bin_locations. */
    Optional<InventoryItemEntity> findFirstByBinIdOrderByIdAsc(Long binId);

    /**
     * wms.py commit: SELECT ... FOR UPDATE строк продукта с ORDER BY quantity DESC
     * (жадное распределение от самых полных бинов). PESSIMISTIC_WRITE держит
     * блокировку строк до конца транзакции (commit/rollback).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from InventoryItemEntity i where i.productId = :productId order by i.quantity desc")
    List<InventoryItemEntity> lockRowsByProductIdOrderByQuantityDesc(@Param("productId") Long productId);

    /** Пред-проверка check/commit: SUM(quantity) по продукту без блокировок. */
    @Query("select coalesce(sum(i.quantity), 0) from InventoryItemEntity i where i.productId = :productId")
    long sumQuantityByProductId(@Param("productId") Long productId);

    /** GET /inventory/totals: SUM с group by по всем продуктам. */
    @Query("select new com.shop.warehouse.presentation.dto.ProductTotalQuantity(i.productId, sum(i.quantity)) "
            + "from InventoryItemEntity i group by i.productId")
    List<ProductTotalQuantity> sumQuantitiesByProduct();
}
