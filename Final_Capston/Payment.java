package com.telehealth.entity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public class Payment {
    private int paymentId,invoiceId; private BigDecimal amount; private String paymentMethod,paymentReference; private LocalDateTime paymentDate;
    public Payment() {}
    public int getPaymentId(){return paymentId;} public void setPaymentId(int paymentId){this.paymentId=paymentId;}
    public int getInvoiceId(){return invoiceId;} public void setInvoiceId(int invoiceId){this.invoiceId=invoiceId;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal amount){this.amount=amount;}
    public String getPaymentMethod(){return paymentMethod;} public void setPaymentMethod(String paymentMethod){this.paymentMethod=paymentMethod;}
    public String getPaymentReference(){return paymentReference;} public void setPaymentReference(String paymentReference){this.paymentReference=paymentReference;}
    public LocalDateTime getPaymentDate(){return paymentDate;} public void setPaymentDate(LocalDateTime paymentDate){this.paymentDate=paymentDate;}
    @Override public String toString(){return "Payment "+paymentId+" | "+amount+" | "+paymentMethod;}
}
