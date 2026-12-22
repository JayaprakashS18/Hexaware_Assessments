package com.telehealth.dao;
import com.telehealth.entity.Medicine;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface MedicineDao {
    List<Medicine> findAll(Connection connection);
    Optional<Medicine> findById(Connection connection,int medicineId);
}
