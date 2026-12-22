package com.telehealth.dao;
import java.sql.Connection;
import java.util.List;
import java.util.Map;
public interface ReportDao {
    List<Map<String,Object>> appointmentsPerDoctorWeek(Connection connection);
    List<Map<String,Object>> mostPrescribedMedicines(Connection connection);
    List<Map<String,Object>> revenuePerSpeciality(Connection connection);
}
