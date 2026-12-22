package com.telehealth.dao;
import com.telehealth.entity.Payment;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
public interface PaymentDao {
    int insert(Connection connection,Payment payment);
    List<Payment> findByInvoice(Connection connection,int invoiceId);
    BigDecimal sumByInvoice(Connection connection,int invoiceId);
}
