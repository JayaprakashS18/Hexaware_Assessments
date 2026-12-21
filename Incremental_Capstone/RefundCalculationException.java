package com.travelmate.exception;

public class RefundCalculationException extends Exception {
    public RefundCalculationException(String message) { super(message); }
    public RefundCalculationException(String message, Throwable cause) { super(message, cause); }
}
