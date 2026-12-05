package com.shop.auth.presentation.dto;

/**
 * Форма пользователя — дословно из schemas.UserOut (auth/src/schemas/schemas.py):
 * {id, first_name, last_name, username, email, user_role}.
 */
public record UserResponse(
        long id,
        String first_name,
        String last_name,
        String username,
        String email,
        String user_role
) {
}
