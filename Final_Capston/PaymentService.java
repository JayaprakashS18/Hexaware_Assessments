package com.telehealth.service;
import com.telehealth.dao.InvoiceDao;
import com.telehealth.dao.PaymentDao;
import com.telehealth.entity.*;
import com.telehealth.exception.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
public class PaymentService {
    private static final Set<String> METHODS=Set.of("CASH","UPI","CARD","BANK_TRANSFER");
    private final InvoiceDao invoiceDao; private final PaymentDao paymentDao; private final Supplier<Connection> connectionSupplier; private final Clock clock;
    public PaymentService(InvoiceDao invoiceDao,PaymentDao paymentDao,Supplier<Connection> connectionSupplier,Clock clock){this.invoiceDao=invoiceDao;this.paymentDao=paymentDao;this.connectionSupplier=connectionSupplier;this.clock=clock;}
    public int record(Payment payment){
        if(payment.getAmount()==null||payment.getAmount().compareTo(BigDecimal.ZERO)<=0)throw new ValidationException("Payment amount must be greater than zero.");
        if(!METHODS.contains(payment.getPaymentMethod()))throw new ValidationException("Invalid payment method.");
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            Invoice invoice=invoiceDao.findById(c,payment.getInvoiceId()).orElseThrow(()->new NotFoundException("Invoice not found: "+payment.getInvoiceId()));
            try(PreparedStatement s=c.prepareStatement("SELECT invoice_id FROM invoices WHERE invoice_id=? FOR UPDATE")){s.setInt(1,invoice.getInvoiceId());s.executeQuery();}
            BigDecimal paid=paymentDao.sumByInvoice(c,invoice.getInvoiceId());
            BigDecimal outstanding=invoice.getTotalAmount().subtract(paid);
            if(payment.getAmount().compareTo(outstanding)>0)throw new BusinessRuleException("Payment exceeds outstanding invoice balance.");
            if(payment.getPaymentDate()==null)payment.setPaymentDate(LocalDateTime.now(clock));
            int id=paymentDao.insert(c,payment);
            BigDecimal newPaid=paid.add(payment.getAmount());
            PaymentStatus status=calculatePaymentStatus(invoice.getTotalAmount(),newPaid);
            invoiceDao.updatePaymentStatus(c,invoice.getInvoiceId(),status.name());c.commit();return id;
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to record payment.",e);}
    }
    public List<Payment> findByInvoice(int invoiceId){try(Connection c=connectionSupplier.get()){return paymentDao.findByInvoice(c,invoiceId);}catch(SQLException e){throw new DatabaseOperationException("Unable to list payments.",e);}}
    public BigDecimal totalPaid(int invoiceId){try(Connection c=connectionSupplier.get()){return paymentDao.sumByInvoice(c,invoiceId);}catch(SQLException e){throw new DatabaseOperationException("Unable to calculate paid amount.",e);}}
    public List<Invoice> findInvoices(){try(Connection c=connectionSupplier.get()){return invoiceDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list invoices.",e);}}
    public Invoice findInvoice(int invoiceId){try(Connection c=connectionSupplier.get()){return invoiceDao.findById(c,invoiceId).orElseThrow(()->new NotFoundException("Invoice not found: "+invoiceId));}catch(SQLException e){throw new DatabaseOperationException("Unable to read invoice.",e);}}
    public static PaymentStatus calculatePaymentStatus(BigDecimal total,BigDecimal paid){
        if(paid.compareTo(BigDecimal.ZERO)<=0)return PaymentStatus.PENDING;
        if(paid.compareTo(total)>=0)return PaymentStatus.PAID;
        return PaymentStatus.PARTIAL;
    }
}
