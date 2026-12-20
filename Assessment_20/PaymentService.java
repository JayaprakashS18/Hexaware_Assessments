package com.example.payments;

public class PaymentService {
    private final RefundValidator refundValidator = new RefundValidator();

    public String requestRefund(Payment payment, double amount) {
        if (!refundValidator.isValid(payment, amount)) {
            throw new IllegalArgumentException("Refund request is invalid or ineligible");
        }
        return "Refund accepted for " + payment.getPaymentId();
    }
}
