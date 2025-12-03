package com.example.demo.exception;

public class ValidationException extends RuntimeException {
    private final int code;

    public ValidationException(String message) {
        super(message);
        this.code = 422;
    }

    public ValidationException(int code, String message) {
        super(message);
        this.code = code;
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
        this.code = 422;
    }

    public ValidationException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}