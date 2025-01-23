package com.ina.common.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JwtValidationException extends RuntimeException {

    private String message;
    private int error;

    public JwtValidationException(String message, int error) {
        super(message);
        this.message = message;
        this.error = error;
    }
}
