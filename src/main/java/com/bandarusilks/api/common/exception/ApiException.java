package com.bandarusilks.api.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Generic exception for shop-domain errors (not found, insufficient stock,
 * empty cart, payment verification failure, etc.) carrying the HTTP status
 * to respond with.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
