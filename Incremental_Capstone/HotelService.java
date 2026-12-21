package com.travelmate.dao;

import com.travelmate.entity.Hotel;
import java.sql.SQLException;
import java.util.*;

/** JDBC service for the hotel table. */
public class HotelService extends AbstractJdbcService implements IHotelService {
    public HotelService() { super("Hotel"); }
    @Override public Hotel getHotelById(int id)throws SQLException{Map<String,Object>r=repository.findById("Hotel",id);return r.isEmpty()?null:toHotel(r);}
    @Override public List<Hotel> getAllHotels()throws SQLException{List<Hotel>v=new ArrayList<>();for(Map<String,Object>r:repository.findAll("Hotel"))v.add(toHotel(r));return v;}
    @Override public int addHotel(Hotel h)throws SQLException{return h==null?-1:repository.insert("Hotel",Map.of("HotelName",h.getHotelName(),"City",h.getCity(),"RoomsAvailable",h.getRoomsAvailable(),"PricePerNight",h.getPricePerNight()));}
    @Override public boolean updateHotel(Hotel h)throws SQLException{return h!=null&&repository.update("Hotel",h.getHotelID(),Map.of("HotelName",h.getHotelName(),"City",h.getCity(),"RoomsAvailable",h.getRoomsAvailable(),"PricePerNight",h.getPricePerNight()));}
    @Override public boolean deleteHotel(int id)throws SQLException{return repository.delete("Hotel",id);}
    private Hotel toHotel(Map<String,Object>r){return new Hotel((Integer)r.get("HotelID"),(String)r.get("HotelName"),(String)r.get("City"),((Number)r.get("RoomsAvailable")).intValue(),(java.math.BigDecimal)r.get("PricePerNight")); }
}
