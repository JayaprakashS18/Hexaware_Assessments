package com.telehealth.entity;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
public class Doctor {
    private int doctorId; private String fullName; private String qualification; private int experienceYears;
    private BigDecimal consultationFee; private String phone; private String email; private boolean active;
    private List<Integer> specialityIds = new ArrayList<>();
    public Doctor() {}
    public Doctor(String fullName,String qualification,int experienceYears,BigDecimal consultationFee,String phone,String email,boolean active){
        this.fullName=fullName; this.qualification=qualification; this.experienceYears=experienceYears;
        this.consultationFee=consultationFee; this.phone=phone; this.email=email; this.active=active;
    }
    public int getDoctorId(){return doctorId;} public void setDoctorId(int doctorId){this.doctorId=doctorId;}
    public String getFullName(){return fullName;} public void setFullName(String fullName){this.fullName=fullName;}
    public String getQualification(){return qualification;} public void setQualification(String qualification){this.qualification=qualification;}
    public int getExperienceYears(){return experienceYears;} public void setExperienceYears(int experienceYears){this.experienceYears=experienceYears;}
    public BigDecimal getConsultationFee(){return consultationFee;} public void setConsultationFee(BigDecimal consultationFee){this.consultationFee=consultationFee;}
    public String getPhone(){return phone;} public void setPhone(String phone){this.phone=phone;}
    public String getEmail(){return email;} public void setEmail(String email){this.email=email;}
    public boolean isActive(){return active;} public void setActive(boolean active){this.active=active;}
    public List<Integer> getSpecialityIds(){return specialityIds;} public void setSpecialityIds(List<Integer> specialityIds){this.specialityIds=specialityIds;}
    @Override public String toString(){return doctorId+" | "+fullName+" | "+consultationFee;}
}
