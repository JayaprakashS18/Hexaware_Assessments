package com.telehealth.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class Invoice {
    private int invoiceId,appointmentId; private BigDecimal consultationFee,cancellationFee,totalAmount;
    private PaymentStatus paymentStatus; private LocalDateTime invoiceDate;
    public Invoice() {}
    public int getInvoiceId(){return invoiceId;} public void setInvoiceId(int invoiceId){this.invoiceId=invoiceId;}
    public int getAppointmentId(){return appointmentId;} public void setAppointmentId(int appointmentId){this.appointmentId=appointmentId;}
    public BigDecimal getConsultationFee(){return consultationFee;} public void setConsultationFee(BigDecimal consultationFee){this.consultationFee=consultationFee;}
    public BigDecimal getCancellationFee(){return cancellationFee;} public void setCancellationFee(BigDecimal cancellationFee){this.cancellationFee=cancellationFee;}
    public BigDecimal getTotalAmount(){return totalAmount;} public void setTotalAmount(BigDecimal totalAmount){this.totalAmount=totalAmount;}
    public PaymentStatus getPaymentStatus(){return paymentStatus;} public void setPaymentStatus(PaymentStatus paymentStatus){this.paymentStatus=paymentStatus;}
    public LocalDateTime getInvoiceDate(){return invoiceDate;} public void setInvoiceDate(LocalDateTime invoiceDate){this.invoiceDate=invoiceDate;}
    @Override public String toString(){return "Invoice "+invoiceId+" | Appointment "+appointmentId+" | "+totalAmount+" | "+paymentStatus;}
}
