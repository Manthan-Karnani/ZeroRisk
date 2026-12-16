package com.zerorisk.stock.exception;

import org.springframework.http.HttpStatus;

/** Thrown when we cannot give a price. The message is shown on the page. */
public class StockException extends RuntimeException {

    private final HttpStatus status;

    public StockException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
