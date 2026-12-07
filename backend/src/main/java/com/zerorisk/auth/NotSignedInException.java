package com.zerorisk.auth;

public class NotSignedInException extends RuntimeException {

    public NotSignedInException() {
        super("You are not signed in.");
    }
}
