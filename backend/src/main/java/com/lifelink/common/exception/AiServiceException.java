package com.lifelink.common.exception;

import org.springframework.http.HttpStatus;

public class AiServiceException extends LifeLinkException {

    public AiServiceException(String message) {
        super(message, HttpStatus.SERVICE_UNAVAILABLE);
    }

    public AiServiceException(String message, Throwable cause) {
        super(message, cause, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
