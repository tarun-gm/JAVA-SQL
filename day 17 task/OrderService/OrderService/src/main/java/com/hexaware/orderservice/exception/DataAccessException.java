package com.hexaware.orderservice.exception;

/** Unchecked wrapper so DAO callers are not forced to handle SQLException. */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
