package com.example.booking.repository;

import com.example.booking.model.Booking;
import java.util.Optional;
import java.util.stream.Stream;

public interface BookingDao {
    Booking save(Booking booking);
    Optional<Booking> findById(String id);
    Stream<Booking> findAll();
}
