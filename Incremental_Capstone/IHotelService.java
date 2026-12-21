package com.travelmate.dao;
import com.travelmate.entity.Hotel;
import java.sql.SQLException;
import java.util.List;
public interface IHotelService {
    Hotel getHotelById(int hotelId) throws SQLException;
    List<Hotel> getAllHotels() throws SQLException;
    int addHotel(Hotel hotel) throws SQLException;
    boolean updateHotel(Hotel hotel) throws SQLException;
    boolean deleteHotel(int hotelId) throws SQLException;
}
