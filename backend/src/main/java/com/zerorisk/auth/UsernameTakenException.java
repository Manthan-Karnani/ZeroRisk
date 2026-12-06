package com.zerorisk.auth;

public class UsernameTakenException extends RuntimeException {

    public UsernameTakenException() {
        super("That username is already taken.");
    }
}
