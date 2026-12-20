package com.example.booking.payment;

import java.math.BigDecimal;

public interface PaymentGateway {
    boolean charge(String bookingId, BigDecimal amount);
}
