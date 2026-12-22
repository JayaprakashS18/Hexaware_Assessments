package com.telehealth.dao;
import com.telehealth.entity.DoctorAvailability;
import java.sql.Connection;
import java.util.List;
public interface AvailabilityDao {
    int insert(Connection connection,DoctorAvailability availability);
    List<DoctorAvailability> findByDoctor(Connection connection,int doctorId);
    List<DoctorAvailability> findAll(Connection connection);
}
