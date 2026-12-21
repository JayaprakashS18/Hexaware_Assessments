package com.travelmate.dao;
import com.travelmate.entity.Payment;
import java.sql.SQLException;
import java.util.List;
public interface IPaymentService {
    Payment getPaymentById(int paymentId) throws SQLException;
    List<Payment> getAllPayments() throws SQLException;
    int addPayment(Payment payment) throws SQLException;
    boolean updatePayment(Payment payment) throws SQLException;
    boolean deletePayment(int paymentId) throws SQLException;
}
