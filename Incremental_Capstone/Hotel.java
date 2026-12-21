package com.travelmate.entity;
import java.math.BigDecimal;

public class Hotel implements Bookable {
    private int hotelID;
    private String hotelName;
    private String city;
    private int roomsAvailable;
    private BigDecimal pricePerNight;

    public Hotel() {}
    public Hotel(int hotelID, String hotelName, String city, int roomsAvailable, BigDecimal pricePerNight) {
        this.hotelID = hotelID;
        this.hotelName = hotelName;
        this.city = city;
        this.roomsAvailable = roomsAvailable;
        this.pricePerNight = pricePerNight;
    }

    public int getHotelID() { return hotelID; }
    public void setHotelID(int hotelID) { this.hotelID = hotelID; }
    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public int getRoomsAvailable() { return roomsAvailable; }
    public void setRoomsAvailable(int roomsAvailable) { this.roomsAvailable = roomsAvailable; }
    public BigDecimal getPricePerNight() { return pricePerNight; }
    public void setPricePerNight(BigDecimal pricePerNight) { this.pricePerNight = pricePerNight; }

    @Override
    public boolean checkAvailability(int quantity) {
        return quantity > 0 && roomsAvailable >= quantity;
    }

    @Override
    public void reserve(int quantity) throws com.travelmate.exception.InventoryUnavailableException {
        if (quantity <= 0) throw new com.travelmate.exception.InventoryUnavailableException("Reservation quantity must be positive.");
        if (!checkAvailability(quantity)) {
            throw new com.travelmate.exception.InventoryUnavailableException("Insufficient roomsAvailable.");
        }
        roomsAvailable -= quantity;
    }

    @Override
    public void release(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        roomsAvailable += quantity;
    }
}
