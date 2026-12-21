package com.travelmate.dao;

import com.travelmate.entity.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** JDBC service for the booking table. */
public class BookingService extends AbstractJdbcService implements IBookingService {
    public BookingService() { super("Booking"); }
    @Override public Booking getBookingById(int id)throws SQLException{Map<String,Object>r=repository.findById("Booking",id);return r.isEmpty()?null:toBooking(r);}
    @Override public List<Booking> getAllBookings()throws SQLException{List<Booking>v=new ArrayList<>();for(Map<String,Object>r:repository.findAll("Booking"))v.add(toBooking(r));return v;}
    @Override public int addBooking(Booking b)throws SQLException{
        if(b==null)return -1;
        return repository.insert("Booking",Map.of("CustomerID",b.getCustomerID(),"BookingDate",java.sql.Date.valueOf(b.getBookingDate()),"BookingType",b.getBookingType(),"ReferenceID",b.getReferenceID(),"Status",b.getStatus()==null?"Pending":b.getStatus(),"TotalAmount",b.getTotalAmount()==null?java.math.BigDecimal.ZERO:b.getTotalAmount()));
    }
    @Override public boolean updateBooking(Booking b)throws SQLException{return b!=null&&repository.update("Booking",b.getBookingID(),Map.of("CustomerID",b.getCustomerID(),"BookingDate",java.sql.Date.valueOf(b.getBookingDate()),"BookingType",b.getBookingType(),"ReferenceID",b.getReferenceID(),"Status",b.getStatus(),"TotalAmount",b.getTotalAmount()));}
    @Override public boolean deleteBooking(int id)throws SQLException{return repository.delete("Booking",id);}
    private Booking toBooking(Map<String,Object>r){
        SimpleBooking b=new SimpleBooking();
        b.setBookingID((Integer)r.get("BookingID")); b.setCustomerID((Integer)r.get("CustomerID"));
        Object d=r.get("BookingDate");
        if (d instanceof java.sql.Date sqlDate) b.setBookingDate(sqlDate.toLocalDate());
        else if (d instanceof java.sql.Timestamp timestamp) b.setBookingDate(timestamp.toLocalDateTime().toLocalDate());
        else if (d instanceof LocalDate localDate) b.setBookingDate(localDate);
        else if (d != null) b.setBookingDate(LocalDate.parse(d.toString().substring(0,10)));
        b.setBookingType((String)r.get("BookingType")); b.setReferenceID((Integer)r.get("ReferenceID")); b.setStatus((String)r.get("Status")); b.setTotalAmount((java.math.BigDecimal)r.get("TotalAmount"));
        return b;
    }
}
