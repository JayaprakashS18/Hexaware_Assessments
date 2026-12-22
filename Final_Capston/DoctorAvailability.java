package com.telehealth.entity;
import java.time.LocalDateTime;
public class DoctorAvailability {
    private int availabilityId,doctorId; private LocalDateTime startAt,endAt; private String availabilityStatus;
    public DoctorAvailability() {}
    public int getAvailabilityId(){return availabilityId;} public void setAvailabilityId(int availabilityId){this.availabilityId=availabilityId;}
    public int getDoctorId(){return doctorId;} public void setDoctorId(int doctorId){this.doctorId=doctorId;}
    public LocalDateTime getStartAt(){return startAt;} public void setStartAt(LocalDateTime startAt){this.startAt=startAt;}
    public LocalDateTime getEndAt(){return endAt;} public void setEndAt(LocalDateTime endAt){this.endAt=endAt;}
    public String getAvailabilityStatus(){return availabilityStatus;} public void setAvailabilityStatus(String availabilityStatus){this.availabilityStatus=availabilityStatus;}
    @Override public String toString(){return availabilityId+" | "+startAt+" - "+endAt+" | "+availabilityStatus;}
}
