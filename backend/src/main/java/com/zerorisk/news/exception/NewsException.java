package com.zerorisk.news.exception;

/** Thrown when the news could not be fetched. The message is shown on the page. */
public class NewsException extends RuntimeException {

    public NewsException(String message) {
        super(message);
    }
}
