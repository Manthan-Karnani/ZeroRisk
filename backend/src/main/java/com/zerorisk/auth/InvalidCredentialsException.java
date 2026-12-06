package com.zerorisk.auth;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        // Same message for "no such user" and "wrong password" so attackers
        // cannot find out which usernames exist.
        super("Invalid username or password.");
    }
}
