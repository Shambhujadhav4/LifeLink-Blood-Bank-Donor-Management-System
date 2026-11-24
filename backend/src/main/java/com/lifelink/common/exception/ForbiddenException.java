package com.lifelink.common.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenException extends LifeLinkException {

    public ForbiddenException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
