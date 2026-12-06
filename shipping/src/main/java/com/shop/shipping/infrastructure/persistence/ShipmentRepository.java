package com.shop.shipping.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Репозиторий таблицы shipments — запросы роутера shipping.py.
 */
public interface ShipmentRepository extends JpaRepository<ShipmentEntity, Long> {

    boolean existsByTrackingCode(String trackingCode);

    Optional<ShipmentEntity> findByTrackingCode(String trackingCode);

    /**
     * Пагинация как в Python (query.order_by(created_at.desc()).offset(skip).limit(limit)):
     * skip — это OFFSET, а не номер страницы; новейшие первыми.
     * GET /shipping/list без фильтра.
     */
    @Query("""
            select s from ShipmentEntity s
            order by s.createdAt desc
            limit :limit
            offset :skip
            """)
    List<ShipmentEntity> fetchPage(@Param("skip") long skip, @Param("limit") int limit);

    /** GET /shipping/list?status=... — тот же запрос с фильтром по статусу. */
    @Query("""
            select s from ShipmentEntity s
            where s.status = :status
            order by s.createdAt desc
            limit :limit
            offset :skip
            """)
    List<ShipmentEntity> fetchPageByStatus(@Param("status") String status,
                                           @Param("skip") long skip, @Param("limit") int limit);
}
