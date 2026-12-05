package com.shop.auth.presentation.dto;

/**
 * Ответ register/login — форма дословно из роутеров Python
 * (auth/src/presentation/routers/register.py, login.py):
 * {"message": ..., "user": {...}}.
 */
public record AuthResponse(
        String message,
        UserResponse user
) {
}
