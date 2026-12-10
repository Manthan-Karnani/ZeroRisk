package com.zerorisk.auth.dto;

/** Returned after a successful sign-in or sign-up. Never contains the password or its hash. */
public class AuthResponse {
    private final Long id;
    private final String username;

    public AuthResponse(Long id, String username) {
        this.id = id;
        this.username = username;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }
}
