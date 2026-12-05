package com.shop.warehouse.error;

/** HTTP 400 — сообщение в поле detail (эквивалент HTTPException(400, ...) в Python). */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
