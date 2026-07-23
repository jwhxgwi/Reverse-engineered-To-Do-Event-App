package com.todoapp.exception;

public class ResourceNotFoundException extends RuntimeException {

    private final String detail;

    public ResourceNotFoundException(String message, String detail) {
        super(message);
        this.detail = detail;
    }

    public String getDetail() {
        return detail;
    }
}
