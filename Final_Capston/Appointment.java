package com.telehealth.entity;
import java.time.LocalDateTime;
public class Appointment {
    private int appointmentId,patientId,doctorId; private LocalDateTime startAt,endAt;
    private AppointmentStatus status; private ConsultationType consultationType; private boolean followUp;
    private Integer followUpOfAppointmentId; private String consultationNotes; private LocalDateTime createdAt;
    public Appointment() {}
    public int getAppointmentId(){return appointmentId;} public void setAppointmentId(int appointmentId){this.appointmentId=appointmentId;}
    public int getPatientId(){return patientId;} public void setPatientId(int patientId){this.patientId=patientId;}
    public int getDoctorId(){return doctorId;} public void setDoctorId(int doctorId){this.doctorId=doctorId;}
    public LocalDateTime getStartAt(){return startAt;} public void setStartAt(LocalDateTime startAt){this.startAt=startAt;}
    public LocalDateTime getEndAt(){return endAt;} public void setEndAt(LocalDateTime endAt){this.endAt=endAt;}
    public AppointmentStatus getStatus(){return status;} public void setStatus(AppointmentStatus status){this.status=status;}
    public ConsultationType getConsultationType(){return consultationType;} public void setConsultationType(ConsultationType consultationType){this.consultationType=consultationType;}
    public boolean isFollowUp(){return followUp;} public void setFollowUp(boolean followUp){this.followUp=followUp;}
    public Integer getFollowUpOfAppointmentId(){return followUpOfAppointmentId;} public void setFollowUpOfAppointmentId(Integer followUpOfAppointmentId){this.followUpOfAppointmentId=followUpOfAppointmentId;}
    public String getConsultationNotes(){return consultationNotes;} public void setConsultationNotes(String consultationNotes){this.consultationNotes=consultationNotes;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime createdAt){this.createdAt=createdAt;}
    @Override public String toString(){return appointmentId+" | "+startAt+" | "+status+" | "+consultationType;}
}
