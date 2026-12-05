package com.shop.warehouse.infrastructure.persistence;


import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы warehouses — запросы роутера warehouses.py.
 */
public interface WarehouseRepository extends JpaRepository<WarehouseEntity, Long> {
}
