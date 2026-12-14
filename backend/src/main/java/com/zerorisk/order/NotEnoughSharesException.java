package com.zerorisk.order;

public class NotEnoughSharesException extends RuntimeException {

    public NotEnoughSharesException() {
        super("Not enough shares.");
    }
}
