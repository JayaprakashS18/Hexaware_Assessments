package com.travelmate.dao;
import com.travelmate.entity.Tour;
import java.sql.SQLException;
import java.util.List;
public interface ITourService {
    Tour getTourById(int tourId) throws SQLException;
    List<Tour> getAllTours() throws SQLException;
    int addTour(Tour tour) throws SQLException;
    boolean updateTour(Tour tour) throws SQLException;
    boolean deleteTour(int tourId) throws SQLException;
}
