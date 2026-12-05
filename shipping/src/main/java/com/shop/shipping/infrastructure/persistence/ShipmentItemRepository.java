package com.shop.shipping.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы shipment_items — элементы сохраняются каскадом
 * вместе с ShipmentEntity, отдельные запросы роутеру не нужны.
 */
public interface ShipmentItemRepository extends JpaRepository<ShipmentItemEntity, Long> {
}
