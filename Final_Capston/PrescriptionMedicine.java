package com.telehealth.entity;
public class PrescriptionMedicine {
    private int prescriptionId,medicineId,durationDays; private String dosage,frequency,instructions;
    public PrescriptionMedicine() {}
    public int getPrescriptionId(){return prescriptionId;} public void setPrescriptionId(int prescriptionId){this.prescriptionId=prescriptionId;}
    public int getMedicineId(){return medicineId;} public void setMedicineId(int medicineId){this.medicineId=medicineId;}
    public int getDurationDays(){return durationDays;} public void setDurationDays(int durationDays){this.durationDays=durationDays;}
    public String getDosage(){return dosage;} public void setDosage(String dosage){this.dosage=dosage;}
    public String getFrequency(){return frequency;} public void setFrequency(String frequency){this.frequency=frequency;}
    public String getInstructions(){return instructions;} public void setInstructions(String instructions){this.instructions=instructions;}
}
