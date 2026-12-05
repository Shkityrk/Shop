package com.shop.shipping.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Репозиторий таблицы shipments — запросы роутера shipping.py.
 */
public interface ShipmentRepository extends JpaRepository<ShipmentEntity, Long> {

    boolean existsByTrackingCode(String trackingCode);

    Optional<ShipmentEntity> findByTrackingCode(String trackingCode);

    /** GET /list без фильтра — новейшие первыми (order_by created_at.desc). */
    List<ShipmentEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /** GET /list?status=... — новейшие первыми (order_by created_at.desc). */
    List<ShipmentEntity> findAllByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}
