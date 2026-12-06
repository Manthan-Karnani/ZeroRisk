package com.zerorisk.common;

/** Shape of every error the API returns: {"message": "..."} */
public record ApiError(String message) {
}
