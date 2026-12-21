package com.travelmate.entity;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {
    private int paymentID;
    private int bookingID;
    private BigDecimal amountPaid;
    private LocalDate paymentDate;
    private String method;

    public Payment() {}
    public Payment(int paymentID, int bookingID, BigDecimal amountPaid, LocalDate paymentDate, String method) {
        this.paymentID = paymentID;
        this.bookingID = bookingID;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.method = method;
    }

    public int getPaymentID() { return paymentID; }
    public void setPaymentID(int paymentID) { this.paymentID = paymentID; }
    public int getBookingID() { return bookingID; }
    public void setBookingID(int bookingID) { this.bookingID = bookingID; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
