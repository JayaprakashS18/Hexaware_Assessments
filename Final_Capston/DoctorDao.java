package com.telehealth.dao;
import com.telehealth.entity.Doctor;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface DoctorDao {
    int insert(Connection connection, Doctor doctor);
    void insertSpeciality(Connection connection,int doctorId,int specialityId);
    Optional<Doctor> findById(Connection connection,int doctorId);
    List<Doctor> findAll(Connection connection);
    List<Integer> findSpecialityIds(Connection connection,int doctorId);
}
