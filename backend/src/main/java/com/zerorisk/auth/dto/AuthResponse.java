package com.zerorisk.auth.dto;

import com.zerorisk.user.entity.User;

import java.math.BigDecimal;

/** Returned after a successful sign-in or sign-up. Never contains the password or its hash. */
public class AuthResponse {
    private final Long id;
    private final String username;
    private final BigDecimal balance;

    public AuthResponse(Long id, String username, BigDecimal balance) {
        this.id = id;
        this.username = username;
        this.balance = balance;
    }

    public static AuthResponse of(User user) {
        return new AuthResponse(user.getId(), user.getUsername(), user.getBalance());
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
