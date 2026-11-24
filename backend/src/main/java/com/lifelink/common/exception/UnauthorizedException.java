package com.lifelink.common.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedException extends LifeLinkException {

    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
