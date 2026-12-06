package com.zerorisk.auth.dto;

/** Returned after a successful sign-in or sign-up. Never contains the password or its hash. */
public record AuthResponse(Long id, String username) {
}
