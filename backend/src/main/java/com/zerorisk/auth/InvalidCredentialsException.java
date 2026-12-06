package com.zerorisk.auth;

public class InvalidCredentialsException extends RuntimeException {

    // Same message for "no such user" and "wrong password" so attackers
    // cannot find out which usernames exist.
    private static final String MESSAGE = "Invalid username or password.";

    /** Also tells the user how many tries are left before the 15 minute lock. */
    public InvalidCredentialsException(int attemptsLeft) {
        super(MESSAGE + " " + attemptsLeft + (attemptsLeft == 1 ? " attempt" : " attempts")
                + " left before your account is locked for 15 minutes.");
    }
}
