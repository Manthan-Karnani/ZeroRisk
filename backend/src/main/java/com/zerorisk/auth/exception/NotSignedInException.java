package com.zerorisk.auth.exception;

public class NotSignedInException extends RuntimeException {

    public NotSignedInException() {
        super("You are not signed in.");
    }
}
