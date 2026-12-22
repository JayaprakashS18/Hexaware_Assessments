package com.telehealth.dao;
import com.telehealth.entity.Appointment;
import com.telehealth.entity.AppointmentStatus;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
public interface AppointmentDao {
    int insert(Connection connection, Appointment appointment);
    Optional<Appointment> findById(Connection connection,int appointmentId);
    List<Appointment> findAll(Connection connection);
    List<Appointment> findByPatient(Connection connection,int patientId);
    List<Appointment> findByDoctor(Connection connection,int doctorId);
    boolean hasConflict(Connection connection,int doctorId,LocalDateTime start,LocalDateTime end,Integer excludeId);
    void reschedule(Connection connection,int appointmentId,LocalDateTime start,LocalDateTime end);
    void updateStatus(Connection connection,int appointmentId,AppointmentStatus status);
    void completeWithNotes(Connection connection,int appointmentId,String notes);
}
