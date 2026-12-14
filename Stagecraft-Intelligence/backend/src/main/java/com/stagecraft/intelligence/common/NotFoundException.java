package com.stagecraft.intelligence.common;

import org.springframework.http.HttpStatus;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }

    public static NotFoundException of(String entity, Object id) {
        return new NotFoundException(entity + " not found: " + id);
    }

    public HttpStatus status() {
        return HttpStatus.NOT_FOUND;
    }
}
