package com.telehealth.exception;
public class TelehealthException extends RuntimeException {
    public TelehealthException(String message) { super(message); }
    public TelehealthException(String message, Throwable cause) { super(message, cause); }
}
