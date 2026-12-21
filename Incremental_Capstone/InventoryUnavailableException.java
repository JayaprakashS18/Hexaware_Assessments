package com.travelmate.exception;

public class InventoryUnavailableException extends Exception {
    public InventoryUnavailableException(String message) { super(message); }
    public InventoryUnavailableException(String message, Throwable cause) { super(message, cause); }
}
