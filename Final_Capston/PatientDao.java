package com.telehealth.dao;
import com.telehealth.entity.Patient;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface PatientDao {
    int insert(Connection connection, Patient patient);
    Optional<Patient> findById(Connection connection,int patientId);
    Optional<Patient> findByPhoneOrEmail(Connection connection,String phone,String email);
    List<Patient> findAll(Connection connection);
}
