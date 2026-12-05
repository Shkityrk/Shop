package com.shop.shipping.application;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shop.common.error.NotFoundException;
import com.shop.shipping.error.TrackingCodeGenerationException;
import com.shop.shipping.infrastructure.persistence.ShipmentEntity;
import com.shop.shipping.infrastructure.persistence.ShipmentItemEntity;
import com.shop.shipping.infrastructure.persistence.ShipmentRepository;

/**
 * Бизнес-логика роутера shipping.py.
 *
 * Строки ошибок дословно из Python (пользовательский контракт через gateway):
 * 404 «Shipment not found», 500 «Failed to generate unique tracking code».
 */
@Service
public class ShipmentService {

    /** Формат tracking-кода: "SH" + 9 случайных цифр, до 10 попыток. */
    private static final String TRACKING_PREFIX = "SH";
    private static final int TRACKING_DIGITS = 9;
    private static final int TRACKING_ATTEMPTS = 10;

    private static final String STATUS_CREATED = "created";

    private static final String SHIPMENT_NOT_FOUND = "Shipment not found";

    private final ShipmentRepository shipmentRepository;

    public ShipmentService(ShipmentRepository shipmentRepository) {
        this.shipmentRepository = shipmentRepository;
    }

    /** POST /shipping/ — создание доставки с items в одной транзакции. */
    @Transactional
    public ShipmentEntity createShipment(Long orderId, Long userId, String address,
                                         Long courierId, List<ShipmentItemEntity> items) {
        String trackingCode = generateTrackingCode();
        ShipmentEntity shipment = new ShipmentEntity(orderId, userId, address,
                trackingCode, STATUS_CREATED, courierId);
        shipment.addItems(items);
        return shipmentRepository.save(shipment);
    }

    /** GET /shipping/list — новейшие первыми, опциональный фильтр по статусу. */
    @Transactional(readOnly = true)
    public List<ShipmentEntity> listShipments(int skip, int limit, String status) {
        // LIMIT 0 в Python (SQLAlchemy .limit(0)) отдавал пустой список,
        // а PageRequest.of(skip, 0) бросил бы исключение -> 500.
        if (limit == 0) {
            return List.of();
        }
        Pageable page = PageRequest.of(skip, limit);
        if (status == null || status.isBlank()) {
            return shipmentRepository.findAllByOrderByCreatedAtDesc(page);
        }
        return shipmentRepository.findAllByStatusOrderByCreatedAtDesc(status, page);
    }

    /** GET /shipping/{tracking_code} — 404 «Shipment not found», если нет. */
    @Transactional(readOnly = true)
    public ShipmentEntity getShipment(String trackingCode) {
        return shipmentRepository.findByTrackingCode(trackingCode)
                .orElseThrow(() -> new NotFoundException(SHIPMENT_NOT_FOUND));
    }

    /** PATCH /shipping/{tracking_code}/status — обновить status и/или courier_id. */
    @Transactional
    public ShipmentEntity updateShipmentStatus(String trackingCode, String status, Long courierId) {
        ShipmentEntity shipment = getShipment(trackingCode);
        shipment.setStatus(status);
        if (courierId != null) {
            shipment.setCourierId(courierId);
        }
        return shipment;
    }

    /**
     * Генерация "SH" + 9 случайных цифр с проверкой уникальности в БД,
     * до 10 попыток (как _generate_tracking_code в Python).
     */
    private String generateTrackingCode() {
        SecureRandom random = new SecureRandom();
        for (int attempt = 0; attempt < TRACKING_ATTEMPTS; attempt++) {
            StringBuilder code = new StringBuilder(TRACKING_PREFIX);
            for (int i = 0; i < TRACKING_DIGITS; i++) {
                code.append(random.nextInt(10));
            }
            if (!shipmentRepository.existsByTrackingCode(code.toString())) {
                return code.toString();
            }
        }
        throw new TrackingCodeGenerationException("Failed to generate unique tracking code");
    }
}
