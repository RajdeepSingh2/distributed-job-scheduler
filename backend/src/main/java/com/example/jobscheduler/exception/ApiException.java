package com.example.jobscheduler.exception;

public class ApiException extends RuntimeException {
    public ApiException(String message) {
        super(message);
    }
}
