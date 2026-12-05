package com.shop.shipping.error;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.shop.common.error.NotFoundException;

/**
 * Маппит shipping-ошибки в ProblemDetail с полем detail — те же формы,
 * что отдавали HTTPException в Python-сервисе. @Order(HIGHEST_PRECEDENCE),
 * чтобы специфичные shipping-ошибки не перехватывались общим
 * @ExceptionHandler(Exception.class) из common.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ShipmentExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ProblemDetail> notFound(NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(TrackingCodeGenerationException.class)
    public ResponseEntity<ProblemDetail> trackingCode(TrackingCodeGenerationException ex) {
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String message) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, message);
        return ResponseEntity.status(status).body(body);
    }
}
