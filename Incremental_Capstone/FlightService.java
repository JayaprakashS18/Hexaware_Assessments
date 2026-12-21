package com.travelmate.dao;

import com.travelmate.entity.Flight;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.sql.Date;
import java.util.*;

/** JDBC service for the flight table. */
public class FlightService extends AbstractJdbcService implements IFlightService {
    public FlightService() { super("Flight"); }
    @Override public Flight getFlightById(int id) throws SQLException { Map<String,Object> r=repository.findById("Flight",id); return r.isEmpty()?null:toFlight(r); }
    @Override public List<Flight> getAllFlights() throws SQLException { List<Flight> v=new ArrayList<>(); for(Map<String,Object> r:repository.findAll("Flight"))v.add(toFlight(r)); return v; }
    @Override public int addFlight(Flight f) throws SQLException { return f==null?-1:repository.insert("Flight",Map.of("FlightNumber",f.getFlightNumber(),"Origin",f.getOrigin(),"Destination",f.getDestination(),"DepartureTime",Timestamp.valueOf(f.getDepartureTime()),"SeatsAvailable",f.getSeatsAvailable(),"Price",f.getPrice())); }
    @Override public boolean updateFlight(Flight f) throws SQLException { return f!=null&&repository.update("Flight",f.getFlightID(),Map.of("FlightNumber",f.getFlightNumber(),"Origin",f.getOrigin(),"Destination",f.getDestination(),"DepartureTime",Timestamp.valueOf(f.getDepartureTime()),"SeatsAvailable",f.getSeatsAvailable(),"Price",f.getPrice())); }
    @Override public boolean deleteFlight(int id) throws SQLException { return repository.delete("Flight",id); }
    private Flight toFlight(Map<String,Object> r) {
        Object departure=r.get("DepartureTime");
        LocalDateTime departureTime;
        if (departure instanceof Timestamp timestamp) departureTime=timestamp.toLocalDateTime();
        else if (departure instanceof LocalDateTime localDateTime) departureTime=localDateTime;
        else if (departure instanceof Date sqlDate) departureTime=sqlDate.toLocalDate().atStartOfDay();
        else if (departure instanceof java.util.Date utilDate)
            departureTime=new Timestamp(utilDate.getTime()).toLocalDateTime();
        else if (departure != null) departureTime=LocalDateTime.parse(departure.toString().replace(' ','T'));
        else departureTime=null;
        return new Flight((Integer)r.get("FlightID"),(String)r.get("FlightNumber"),(String)r.get("Origin"),(String)r.get("Destination"),departureTime,((Number)r.get("SeatsAvailable")).intValue(),(java.math.BigDecimal)r.get("Price"));
    }
}
