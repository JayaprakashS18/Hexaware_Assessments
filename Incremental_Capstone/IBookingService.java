package com.travelmate.dao;
import com.travelmate.entity.Booking;
import java.sql.SQLException;
import java.util.List;
public interface IBookingService {
    Booking getBookingById(int bookingId) throws SQLException;
    List<Booking> getAllBookings() throws SQLException;
    int addBooking(Booking booking) throws SQLException;
    boolean updateBooking(Booking booking) throws SQLException;
    boolean deleteBooking(int bookingId) throws SQLException;
}
