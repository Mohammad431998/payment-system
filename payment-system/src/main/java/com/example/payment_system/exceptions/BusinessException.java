package com.example.payment_system.exceptions;


public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
