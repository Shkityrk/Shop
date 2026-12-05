package com.shop.auth.presentation.dto;

/**
 * Ответ logout — форма дословно из auth/src/presentation/routers/logout.py:
 * {"message": "Успешный выход"}.
 */
public record MessageResponse(
        String message
) {
}
