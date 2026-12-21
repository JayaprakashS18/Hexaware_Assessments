package com.travelmate.dao;

import com.travelmate.entity.Payment;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/** JDBC service for the payment table. */
public class PaymentService extends AbstractJdbcService implements IPaymentService {
    public PaymentService() { super("Payment"); }
    @Override public Payment getPaymentById(int id)throws SQLException{Map<String,Object>r=repository.findById("Payment",id);return r.isEmpty()?null:toPayment(r);}
    @Override public List<Payment> getAllPayments()throws SQLException{List<Payment>v=new ArrayList<>();for(Map<String,Object>r:repository.findAll("Payment"))v.add(toPayment(r));return v;}
    @Override public int addPayment(Payment p)throws SQLException{return p==null?-1:repository.insert("Payment",Map.of("BookingID",p.getBookingID(),"AmountPaid",p.getAmountPaid(),"PaymentDate",java.sql.Date.valueOf(p.getPaymentDate()),"Method",p.getMethod()));}
    @Override public boolean updatePayment(Payment p)throws SQLException{return p!=null&&repository.update("Payment",p.getPaymentID(),Map.of("BookingID",p.getBookingID(),"AmountPaid",p.getAmountPaid(),"PaymentDate",java.sql.Date.valueOf(p.getPaymentDate()),"Method",p.getMethod()));}
    @Override public boolean deletePayment(int id)throws SQLException{return repository.delete("Payment",id);}
    private Payment toPayment(Map<String,Object>r){
        Object d=r.get("PaymentDate");
        LocalDate date;
        if(d instanceof java.sql.Date sqlDate) date=sqlDate.toLocalDate();
        else if(d instanceof java.sql.Timestamp timestamp) date=timestamp.toLocalDateTime().toLocalDate();
        else if(d instanceof LocalDate localDate) date=localDate;
        else if(d!=null) date=LocalDate.parse(d.toString().substring(0,10));
        else date=null;
        return new Payment((Integer)r.get("PaymentID"),(Integer)r.get("BookingID"),(java.math.BigDecimal)r.get("AmountPaid"),date,(String)r.get("Method"));
    }
}
