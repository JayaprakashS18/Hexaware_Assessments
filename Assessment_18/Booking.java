package com.example.booking.model;

import java.math.BigDecimal;

public class Booking {
    private final String id;
    private final String customerName;
    private final int seatCount;
    private final BigDecimal amount;

    public Booking(String id, String customerName, int seatCount, BigDecimal amount) {
        this.id = id;
        this.customerName = customerName;
        this.seatCount = seatCount;
        this.amount = amount;
    }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public int getSeatCount() { return seatCount; }
    public BigDecimal getAmount() { return amount; }
}
