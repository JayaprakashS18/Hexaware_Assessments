
package com.travelmate.entity;

import java.math.BigDecimal;
import com.travelmate.exception.RefundCalculationException;

public class SimpleBooking extends Booking {

    @Override
    public BigDecimal calculateTotal() {
        if (getTotalAmount() == null)
            throw new IllegalStateException("Total amount is not set.");

        return getTotalAmount();
    }

    @Override
    public BigDecimal calculateRefund() throws RefundCalculationException {
        if (getTotalAmount() == null ||
            getTotalAmount().compareTo(BigDecimal.ZERO) < 0)
            throw new RefundCalculationException("Invalid booking refund amount.");

        return getTotalAmount();
    }

    @Override
    public String toString() {
        return "Booking ID: " + getBookingID()
                + "\nBooking Date: " + getBookingDate()
                + "\nStatus: " + getStatus()
                + "\nTotal Amount: " + getTotalAmount();
    }
}
