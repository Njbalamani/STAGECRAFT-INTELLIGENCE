package com.stagecraft.intelligence.common;

import org.springframework.http.HttpStatus;

public class DomainConflictException extends RuntimeException {
    public DomainConflictException(String message) {
        super(message);
    }

    public HttpStatus status() {
        return HttpStatus.CONFLICT;
    }
}
