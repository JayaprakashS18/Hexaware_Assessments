package com.travelmate.exception;

public class PassportValidationException extends Exception {
    public PassportValidationException(String message) { super(message); }
    public PassportValidationException(String message, Throwable cause) { super(message, cause); }
}
