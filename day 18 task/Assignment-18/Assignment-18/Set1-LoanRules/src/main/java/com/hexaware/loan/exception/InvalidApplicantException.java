package com.hexaware.loan.exception;

/** Thrown when the application data itself is invalid (not merely ineligible). */
public class InvalidApplicantException extends IllegalArgumentException {
    public InvalidApplicantException(String message) { super(message); }
}
