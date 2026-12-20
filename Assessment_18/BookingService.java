package com.example.booking.service;

import com.example.booking.exception.BookingException;
import com.example.booking.exception.PaymentFailedException;
import com.example.booking.model.Booking;
import com.example.booking.payment.PaymentGateway;
import com.example.booking.repository.BookingDao;
import java.util.Optional;
import java.util.stream.Stream;

public class BookingService {
    private final BookingDao bookingDao;
    private final PaymentGateway paymentGateway;

    public BookingService(BookingDao bookingDao, PaymentGateway paymentGateway) {
        this.bookingDao = bookingDao;
        this.paymentGateway = paymentGateway;
    }

    public Booking createBooking(Booking booking) {
        if (booking == null) throw new IllegalArgumentException("Booking must not be null");
        if (!isSeatAvailable(booking.getSeatCount())) {
            throw new BookingException("At least one seat must be requested");
        }
        final boolean paid;
        try {
            paid = paymentGateway.charge(booking.getId(), booking.getAmount());
        } catch (RuntimeException ex) {
            throw new PaymentFailedException("Payment processing failed", ex);
        }
        if (!paid) throw new PaymentFailedException("Payment was declined");
        try {
            return bookingDao.save(booking);
        } catch (RuntimeException ex) {
            throw new BookingException("Could not save booking", ex);
        }
    }

    public Optional<Booking> findBooking(String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Booking id is required");
        return bookingDao.findById(id);
    }

    public Stream<Booking> streamBookings() {
        return bookingDao.findAll();
    }

    public boolean isSeatAvailable(int requestedSeats) {
        return requestedSeats > 0;
    }
}
