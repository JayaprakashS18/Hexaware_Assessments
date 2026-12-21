package com.travelmate.entity;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.travelmate.exception.BookingCancellationException;
import com.travelmate.exception.BookingNotFoundException;
import com.travelmate.exception.RefundCalculationException;

public abstract class Booking {
    private int bookingID;
    private int customerID;
    private Customer customer;
    private LocalDate bookingDate;
    private String bookingType;
    private int referenceID;
    private String status;
    private BigDecimal totalAmount;

    public Booking() {}
    public Booking(int bookingID, int customerID, LocalDate bookingDate, String bookingType, int referenceID, String status, BigDecimal totalAmount) {
        this.bookingID = bookingID;
        this.customerID = customerID;
        this.bookingDate = bookingDate;
        this.bookingType = bookingType;
        this.referenceID = referenceID;
        this.status = status;
        this.totalAmount = totalAmount;
    }

    public int getBookingID() { return bookingID; }
    public void setBookingID(int bookingID) { this.bookingID = bookingID; }
    public int getCustomerID() { return customerID; }
    public void setCustomerID(int customerID) { this.customerID = customerID; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null) this.customerID = customer.getCustomerID();
    }
    public LocalDate getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public String getBookingType() { return bookingType; }
    public void setBookingType(String bookingType) { this.bookingType = bookingType; }
    public int getReferenceID() { return referenceID; }
    public void setReferenceID(int referenceID) { this.referenceID = referenceID; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public abstract BigDecimal calculateTotal();

    public void confirm() {
        if ("Completed".equalsIgnoreCase(status)) throw new IllegalStateException("A completed booking cannot be changed.");
        status = "Confirmed";
    }

    public void cancel() throws BookingCancellationException {
        if ("Cancelled".equalsIgnoreCase(status)) throw new BookingCancellationException("Booking is already cancelled.");
        if ("Completed".equalsIgnoreCase(status)) throw new BookingCancellationException("A completed booking cannot be cancelled.");
        status = "Cancelled";
    }

    public abstract BigDecimal calculateRefund() throws RefundCalculationException;
}
