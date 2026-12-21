package com.travelmate.exception;

public class InvalidBookingDateException extends Exception {
    public InvalidBookingDateException(String message) { super(message); }
    public InvalidBookingDateException(String message, Throwable cause) { super(message, cause); }
}
