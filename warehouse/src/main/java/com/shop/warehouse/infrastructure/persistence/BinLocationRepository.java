package com.shop.warehouse.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы bin_locations — запросы роутера locations.py.
 */
public interface BinLocationRepository extends JpaRepository<BinLocationEntity, Long> {

    /** Эквивалент фильтра warehouse_id в GET /locations/bins. */
    List<BinLocationEntity> findByWarehouseId(Long warehouseId);
}
