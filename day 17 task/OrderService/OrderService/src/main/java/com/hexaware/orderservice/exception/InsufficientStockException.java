package com.hexaware.orderservice.exception;

/** Business exception: the stored procedure rejected the order (SQLSTATE 45000). */
public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message, Throwable cause) { super(message, cause); }
}
