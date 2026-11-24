package com.lifelink.common.exception;

import org.springframework.http.HttpStatus;

public abstract class LifeLinkException extends RuntimeException {

    private final HttpStatus status;

    public LifeLinkException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public LifeLinkException(String message, Throwable cause, HttpStatus status) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
