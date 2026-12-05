package com.shop.auth.error;

/** HTTP 401 — сообщение в поле detail (эквивалент HTTPException(401, ...) в Python). */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
