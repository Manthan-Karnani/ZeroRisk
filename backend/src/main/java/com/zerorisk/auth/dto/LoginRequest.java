package com.zerorisk.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "Username is required.")
        // No account can have a longer name (sign-up allows 50), and the lock-out table
        // stores the name in a 50 character column.
        @Size(max = 50, message = "Invalid username or password.")
        String username,

        @NotBlank(message = "Password is required.")
        String password
) {
}
