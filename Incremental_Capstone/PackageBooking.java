package com.travelmate.entity;

import java.math.BigDecimal;
import com.travelmate.exception.RefundCalculationException;

/** Package pricing with a configurable 10% default bundle discount. */
public class PackageBooking extends Booking {
    public static final BigDecimal DEFAULT_BUNDLE_DISCOUNT = new BigDecimal("0.10");
    private Flight flight;
    private Hotel hotel;
    private Tour tour;
    private BigDecimal bundleDiscount = DEFAULT_BUNDLE_DISCOUNT;

    public PackageBooking() {}

    public PackageBooking(Flight flight, Hotel hotel, Tour tour) {
        this.flight = flight;
        this.hotel = hotel;
        this.tour = tour;
    }

    public BigDecimal calculateTotal() {
        int components = (flight != null ? 1 : 0) + (hotel != null ? 1 : 0) + (tour != null ? 1 : 0);
        if (components < 2) throw new IllegalArgumentException("A package must contain at least two components.");
        BigDecimal total = BigDecimal.ZERO;
        if (flight != null) total = total.add(flight.getPrice());
        if (hotel != null) total = total.add(hotel.getPricePerNight());
        if (tour != null) total = total.add(tour.getPrice());
        if (components >= 2) total = total.multiply(BigDecimal.ONE.subtract(bundleDiscount));
        setTotalAmount(total);
        return total;
    }
    public void setBundleDiscount(BigDecimal bundleDiscount) {
        if (bundleDiscount == null || bundleDiscount.compareTo(BigDecimal.ZERO) < 0 || bundleDiscount.compareTo(BigDecimal.ONE) >= 0)
            throw new IllegalArgumentException("Bundle discount must be between 0 and 1.");
        this.bundleDiscount = bundleDiscount;
    }
    @Override
    public BigDecimal calculateRefund() throws RefundCalculationException {
        if (getTotalAmount() == null || getTotalAmount().compareTo(BigDecimal.ZERO) < 0)
            throw new RefundCalculationException("Invalid package refund amount.");
        return getTotalAmount();
    }

    public Flight getFlight() { return flight; }
    public void setFlight(Flight flight) { this.flight = flight; }
    public Hotel getHotel() { return hotel; }
    public void setHotel(Hotel hotel) { this.hotel = hotel; }
    public Tour getTour() { return tour; }
    public void setTour(Tour tour) { this.tour = tour; }
}
