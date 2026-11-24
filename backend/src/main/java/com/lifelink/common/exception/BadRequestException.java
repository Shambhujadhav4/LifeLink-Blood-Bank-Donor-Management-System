package com.lifelink.common.exception;

import org.springframework.http.HttpStatus;

public class BadRequestException extends LifeLinkException {

    public BadRequestException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
