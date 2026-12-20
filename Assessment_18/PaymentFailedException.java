package com.example.booking.exception;

public class PaymentFailedException extends BookingException {
    public PaymentFailedException(String message) { super(message); }
    public PaymentFailedException(String message, Throwable cause) { super(message, cause); }
}
