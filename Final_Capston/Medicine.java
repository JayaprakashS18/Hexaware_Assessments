package com.telehealth.entity;
import java.math.BigDecimal;
public class Medicine {
    private int medicineId; private String medicineName,manufacturer,dosageForm; private BigDecimal unitPrice; private boolean active;
    public Medicine() {}
    public int getMedicineId(){return medicineId;} public void setMedicineId(int medicineId){this.medicineId=medicineId;}
    public String getMedicineName(){return medicineName;} public void setMedicineName(String medicineName){this.medicineName=medicineName;}
    public String getManufacturer(){return manufacturer;} public void setManufacturer(String manufacturer){this.manufacturer=manufacturer;}
    public String getDosageForm(){return dosageForm;} public void setDosageForm(String dosageForm){this.dosageForm=dosageForm;}
    public BigDecimal getUnitPrice(){return unitPrice;} public void setUnitPrice(BigDecimal unitPrice){this.unitPrice=unitPrice;}
    public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;}
    @Override public String toString(){return medicineId+" | "+medicineName+" | "+dosageForm;}
}
