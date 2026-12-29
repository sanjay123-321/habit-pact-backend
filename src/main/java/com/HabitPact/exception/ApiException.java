package com.HabitPact.exception;

import org.springframework.http.HttpStatus;

/** An error with the HTTP status and message the app should show. */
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
