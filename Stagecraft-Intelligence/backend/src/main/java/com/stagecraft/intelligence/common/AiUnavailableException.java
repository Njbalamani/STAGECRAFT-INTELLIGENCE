package com.stagecraft.intelligence.common;

import org.springframework.http.HttpStatus;

public class AiUnavailableException extends RuntimeException {
    public AiUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public HttpStatus status() {
        return HttpStatus.SERVICE_UNAVAILABLE;
    }
}
