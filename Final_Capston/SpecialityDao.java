package com.telehealth.dao;
import com.telehealth.entity.Speciality;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
public interface SpecialityDao {
    List<Speciality> findAll(Connection connection);
    Optional<Speciality> findById(Connection connection,int specialityId);
}
