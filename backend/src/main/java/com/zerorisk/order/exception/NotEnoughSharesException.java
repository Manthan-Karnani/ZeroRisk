package com.zerorisk.order.exception;

public class NotEnoughSharesException extends RuntimeException {

    public NotEnoughSharesException() {
        super("Not enough shares.");
    }
}
