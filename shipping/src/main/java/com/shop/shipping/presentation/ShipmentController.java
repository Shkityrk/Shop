package com.shop.shipping.presentation;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.shop.shipping.application.ShipmentService;
import com.shop.shipping.infrastructure.persistence.ShipmentEntity;
import com.shop.shipping.infrastructure.persistence.ShipmentItemEntity;
import com.shop.shipping.presentation.dto.ShipmentCreateRequest;
import com.shop.shipping.presentation.dto.ShipmentItemRequest;
import com.shop.shipping.presentation.dto.ShipmentItemResponse;
import com.shop.shipping.presentation.dto.ShipmentResponse;
import com.shop.shipping.presentation.dto.ShipmentStatusUpdateRequest;

/**
 * Router shipping.py: все эндпоинты под /shipping (в Python корневой роутер
 * собран с prefix="/shipping").
 *
 * POST /shipping/ -> ShipmentRead (tracking = "SH" + 9 случайных цифр,
 * ретрай до 10, статус "created", items включены);
 * GET /shipping/list?skip&limit&status -> список, новейшие первыми, с items;
 * GET /shipping/{tracking_code} -> ShipmentRead, 404 «Shipment not found»;
 * PATCH /shipping/{tracking_code}/status -> обновить status и/или courier_id;
 * GET /shipping/healthcheck -> "ok" (HealthController из common).
 */
@RestController
@RequestMapping("/shipping")
public class ShipmentController {

    private final ShipmentService service;

    public ShipmentController(ShipmentService service) {
        this.service = service;
    }

    /** POST /shipping/ -> ShipmentRead. */
    @PostMapping({"/", ""})
    public ShipmentResponse create(@Valid @RequestBody ShipmentCreateRequest request) {
        List<ShipmentItemRequest> rawItems = request.items();
        List<ShipmentItemEntity> items = rawItems == null ? List.of() : rawItems.stream()
                .map(item -> new ShipmentItemEntity(item.product_id(), item.quantity()))
                .toList();
        ShipmentEntity shipment = service.createShipment(request.order_id(), request.user_id(),
                request.address(), request.courier_id(), items);
        return ShipmentResponse.from(shipment);
    }

    /** GET /shipping/list?skip&limit&status -> список ShipmentRead. */
    @GetMapping("/list")
    public List<ShipmentResponse> list(
            @RequestParam(defaultValue = "0") int skip,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(required = false) String status) {
        return service.listShipments(skip, limit, status).stream()
                .map(ShipmentResponse::from)
                .toList();
    }

    /** GET /shipping/{tracking_code} -> ShipmentRead; 404 «Shipment not found». */
    @GetMapping("/{tracking_code}")
    public ShipmentResponse get(@PathVariable("tracking_code") String trackingCode) {
        return ShipmentResponse.from(service.getShipment(trackingCode));
    }

    /** PATCH /shipping/{tracking_code}/status -> ShipmentRead; 404 «Shipment not found». */
    @PatchMapping("/{tracking_code}/status")
    public ShipmentResponse updateStatus(
            @PathVariable("tracking_code") String trackingCode,
            @Valid @RequestBody ShipmentStatusUpdateRequest request) {
        return ShipmentResponse.from(
                service.updateShipmentStatus(trackingCode, request.status(), request.courier_id()));
    }
}
