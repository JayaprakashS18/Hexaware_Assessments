package com.telehealth.entity;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class Prescription {
    private int prescriptionId,appointmentId; private LocalDate prescribedDate; private String instructions;
    private List<PrescriptionMedicine> medicines=new ArrayList<>();
    public Prescription() {}
    public int getPrescriptionId(){return prescriptionId;} public void setPrescriptionId(int prescriptionId){this.prescriptionId=prescriptionId;}
    public int getAppointmentId(){return appointmentId;} public void setAppointmentId(int appointmentId){this.appointmentId=appointmentId;}
    public LocalDate getPrescribedDate(){return prescribedDate;} public void setPrescribedDate(LocalDate prescribedDate){this.prescribedDate=prescribedDate;}
    public String getInstructions(){return instructions;} public void setInstructions(String instructions){this.instructions=instructions;}
    public List<PrescriptionMedicine> getMedicines(){return medicines;} public void setMedicines(List<PrescriptionMedicine> medicines){this.medicines=medicines;}
    @Override public String toString(){return "Prescription "+prescriptionId+" for appointment "+appointmentId;}
}
