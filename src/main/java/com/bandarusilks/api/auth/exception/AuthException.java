package com.bandarusilks.api.auth.exception;

/**
 * Thrown when registration or login cannot proceed (duplicate username,
 * unknown username, or wrong password).
 */
public class AuthException extends RuntimeException {

    public AuthException(String message) {
        super(message);
    }
}
