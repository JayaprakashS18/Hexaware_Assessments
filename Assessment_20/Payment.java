package com.example.payments;

public class Payment {
    private final String paymentId;
    private final double amount;
    private final String status;

    public Payment(String paymentId, double amount, String status) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.status = status;
    }

    public String getPaymentId() { return paymentId; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
}
