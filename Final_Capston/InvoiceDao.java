package com.telehealth.dao;
import com.telehealth.entity.Invoice;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface InvoiceDao {
    int insert(Connection connection,Invoice invoice);
    Optional<Invoice> findById(Connection connection,int invoiceId);
    Optional<Invoice> findByAppointmentId(Connection connection,int appointmentId);
    List<Invoice> findAll(Connection connection);
    void updatePaymentStatus(Connection connection,int invoiceId,String status);
}
