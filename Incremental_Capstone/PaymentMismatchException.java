package com.travelmate.exception;

public class PaymentMismatchException extends Exception {
    public PaymentMismatchException(String message) { super(message); }
    public PaymentMismatchException(String message, Throwable cause) { super(message, cause); }
}
