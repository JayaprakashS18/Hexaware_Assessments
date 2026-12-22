package com.telehealth.dao;
import com.telehealth.entity.Prescription;
import com.telehealth.entity.PrescriptionMedicine;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface PrescriptionDao {
    int insert(Connection connection,Prescription prescription);
    void insertMedicine(Connection connection,int prescriptionId,PrescriptionMedicine medicine);
    Optional<Prescription> findByAppointmentId(Connection connection,int appointmentId);
    List<PrescriptionMedicine> findMedicines(Connection connection,int prescriptionId);
}
