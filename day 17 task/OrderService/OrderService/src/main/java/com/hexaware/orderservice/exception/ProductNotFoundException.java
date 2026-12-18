package com.hexaware.orderservice.exception;

/** Business exception: unknown product id (SQLSTATE 45001). */
public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(String message, Throwable cause) { super(message, cause); }
}
