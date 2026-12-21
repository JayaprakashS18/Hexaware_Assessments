package com.travelmate.dao;
import com.travelmate.entity.Flight;
import java.sql.SQLException;
import java.util.List;
public interface IFlightService {
    Flight getFlightById(int flightId) throws SQLException;
    List<Flight> getAllFlights() throws SQLException;
    int addFlight(Flight flight) throws SQLException;
    boolean updateFlight(Flight flight) throws SQLException;
    boolean deleteFlight(int flightId) throws SQLException;
}
