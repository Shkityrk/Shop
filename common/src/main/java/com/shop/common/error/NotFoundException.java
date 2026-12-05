package com.shop.common.error;

/** Ресурс не найден — маппится в HTTP 404 с сообщением в поле {@code detail}. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
