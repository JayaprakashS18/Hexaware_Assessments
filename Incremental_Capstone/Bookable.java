package com.travelmate.entity;

import com.travelmate.exception.InventoryUnavailableException;

public interface Bookable {
    boolean checkAvailability(int quantity);
    void reserve(int quantity) throws InventoryUnavailableException;
    void release(int quantity);
}
