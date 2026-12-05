package com.shop.warehouse.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы inventory_movements — записи movements из
 * routers/locations.py, inventory.py и wms.py.
 */
public interface InventoryMovementRepository extends JpaRepository<InventoryMovementEntity, Long> {
}
