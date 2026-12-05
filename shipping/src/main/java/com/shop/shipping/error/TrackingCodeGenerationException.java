package com.shop.shipping.error;

/**
 * Не удалось подобрать уникальный tracking-код за 10 попыток —
 * эквивалент HTTPException(500, ...) в Python-роутере.
 */
public class TrackingCodeGenerationException extends RuntimeException {

    public TrackingCodeGenerationException(String message) {
        super(message);
    }
}
