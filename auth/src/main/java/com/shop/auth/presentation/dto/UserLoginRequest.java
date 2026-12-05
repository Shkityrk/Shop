package com.shop.auth.presentation.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Тело запроса POST /auth/login — поля дословно из schemas.UserLogin
 * (auth/src/schemas/schemas.py): username, password.
 */
public record UserLoginRequest(
        @NotBlank String username,
        @NotBlank String password
) {
}
