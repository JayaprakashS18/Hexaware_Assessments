package com.travelmate.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Flight implements Bookable {
    private int flightID;
    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private int seatsAvailable;
    private BigDecimal price;

    public Flight() {}
    public Flight(int flightID, String flightNumber, String origin, String destination, LocalDateTime departureTime, int seatsAvailable, BigDecimal price) {
        this.flightID = flightID;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.seatsAvailable = seatsAvailable;
        this.price = price;
    }

    public int getFlightID() { return flightID; }
    public void setFlightID(int flightID) { this.flightID = flightID; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(int seatsAvailable) { this.seatsAvailable = seatsAvailable; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    @Override
    public boolean checkAvailability(int quantity) {
        return quantity > 0 && seatsAvailable >= quantity;
    }

    @Override
    public void reserve(int quantity) throws com.travelmate.exception.InventoryUnavailableException {
        if (quantity <= 0) throw new com.travelmate.exception.InventoryUnavailableException("Reservation quantity must be positive.");
        if (!checkAvailability(quantity)) {
            throw new com.travelmate.exception.InventoryUnavailableException("Insufficient flight seats.");
        }
        seatsAvailable -= quantity;
    }

    @Override
    public void release(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");
        seatsAvailable += quantity;
    }
}
