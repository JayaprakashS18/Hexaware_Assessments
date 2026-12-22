package com.telehealth.entity;
public class PatientAllergy {
    private int allergyId,patientId; private String allergenName,severity,reaction;
    public PatientAllergy() {}
    public int getAllergyId(){return allergyId;} public void setAllergyId(int allergyId){this.allergyId=allergyId;}
    public int getPatientId(){return patientId;} public void setPatientId(int patientId){this.patientId=patientId;}
    public String getAllergenName(){return allergenName;} public void setAllergenName(String allergenName){this.allergenName=allergenName;}
    public String getSeverity(){return severity;} public void setSeverity(String severity){this.severity=severity;}
    public String getReaction(){return reaction;} public void setReaction(String reaction){this.reaction=reaction;}
    @Override public String toString(){return allergenName+" ("+severity+")";}
}
