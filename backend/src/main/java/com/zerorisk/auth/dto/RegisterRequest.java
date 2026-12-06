package com.zerorisk.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username is required.")
        @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters.")
        @Pattern(regexp = "^[A-Za-z0-9 ._-]+$",
                message = "Username can only contain letters, numbers, spaces, dots, underscores and hyphens.")
        String username,

        @NotBlank(message = "Password is required.")
        // BCrypt only uses the first 72 bytes, so we cap the length there.
        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters.")
        String password
) {
}
