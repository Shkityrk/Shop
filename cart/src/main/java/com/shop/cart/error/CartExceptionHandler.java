package com.shop.cart.error;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Маппит cart-ошибки в ProblemDetail с полем detail — те же формы,
 * что отдавал HTTPException в Python-сервисе. @Order(HIGHEST_PRECEDENCE),
 * чтобы специфичные cart-ошибки не перехватывались общим
 * @ExceptionHandler(Exception.class) из common.
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CartExceptionHandler {

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ProblemDetail> unauthorized(UnauthorizedException ex) {
        return problem(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(InvalidUserIdFormatException.class)
    public ResponseEntity<ProblemDetail> invalidFormat(InvalidUserIdFormatException ex) {
        return problem(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(com.shop.common.error.NotFoundException.class)
    public ResponseEntity<ProblemDetail> notFound(com.shop.common.error.NotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String message) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, message);
        return ResponseEntity.status(status).body(body);
    }
}
