package com.example.payments;

public class RefundValidator {
    public boolean isValid(Payment payment, double refundAmount) {
        if (payment == null || !"COMPLETED".equals(payment.getStatus())) {
            return false;
        }
        return refundAmount > 0 && refundAmount <= payment.getAmount();
    }
}
