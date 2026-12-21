package com.travelmate.exception;

public class BookingCancellationException extends Exception {
    public BookingCancellationException(String message) { super(message); }
    public BookingCancellationException(String message, Throwable cause) { super(message, cause); }
}
