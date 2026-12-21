package com.travelmate.entity;
import java.math.BigDecimal;

public class Tour implements Bookable {
    private int tourID;
    private String tourName;
    private String city;
    private int slotsAvailable;
    private BigDecimal price;

    public Tour() {}
    public Tour(int tourID, String tourName, String city, int slotsAvailable, BigDecimal price) {
        this.tourID = tourID;
        this.tourName = tourName;
        this.city = city;
        this.slotsAvailable = slotsAvailable;
        this.price = price;
    }

    public int getTourID() { return tourID; }
    public void setTourID(int tourID) { this.tourID = tourID; }
    public String getTourName() { return tourName; }
    public void setTourName(String tourName) { this.tourName = tourName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getSlotsAvailable() { return slotsAvailable; }
    public void setSlotsAvailable(int slotsAvailable) { this.slotsAvailable = slotsAvailable; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public boolean checkAvailability(int quantity) {
        return quantity > 0 && slotsAvailable >= quantity;
    }

    @Override
    public void reserve(int quantity) throws com.travelmate.exception.InventoryUnavailableException {
        if (quantity <= 0) throw new com.travelmate.exception.InventoryUnavailableException("Reservation quantity must be positive.");
        if (!checkAvailability(quantity)) {
            throw new com.travelmate.exception.InventoryUnavailableException("Insufficient slotsAvailable.");
        }
        slotsAvailable -= quantity;
    }

    @Override
    public void release(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        slotsAvailable += quantity;
    }
}
