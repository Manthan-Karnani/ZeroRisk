package com.zerorisk.auth.exception;

public class InvalidCredentialsException extends RuntimeException {

    // Same message for "no such user" and "wrong password" so attackers
    // cannot find out which usernames exist.
    public InvalidCredentialsException() {
        super("Invalid username or password.");
    }
}
