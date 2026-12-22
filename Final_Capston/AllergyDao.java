package com.telehealth.dao;
import com.telehealth.entity.PatientAllergy;
import java.sql.Connection;
import java.util.List;
public interface AllergyDao {
    List<PatientAllergy> findByPatientId(Connection connection,int patientId);
}
