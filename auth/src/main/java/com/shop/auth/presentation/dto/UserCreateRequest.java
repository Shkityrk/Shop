package com.shop.auth.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Тело запроса POST /auth/register — поля дословно из schemas.UserCreate
 * (auth/src/schemas/schemas.py): first_name, last_name, username, email,
 * password, user_role (необязательное, по умолчанию "client").
 */
public record UserCreateRequest(
        @NotBlank String first_name,
        @NotBlank String last_name,
        @NotBlank String username,
        @NotBlank @Email String email,
        @NotBlank String password,
        String user_role
) {
}
