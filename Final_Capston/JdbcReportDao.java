package com.telehealth.dao;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcReportDao implements ReportDao {
    public List<Map<String,Object>> appointmentsPerDoctorWeek(Connection c){return query(c,"SELECT * FROM vw_appointments_per_doctor_week ORDER BY year_week,doctor_name");}
    public List<Map<String,Object>> mostPrescribedMedicines(Connection c){return query(c,"SELECT * FROM vw_most_prescribed_medicines ORDER BY prescription_count DESC,medicine_name");}
    public List<Map<String,Object>> revenuePerSpeciality(Connection c){return query(c,"SELECT * FROM vw_revenue_per_speciality ORDER BY total_revenue DESC");}
    private List<Map<String,Object>> query(Connection c,String sql){List<Map<String,Object>> rows=new ArrayList<>();try(PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){ResultSetMetaData m=r.getMetaData();while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++)row.put(m.getColumnLabel(i),r.getObject(i));rows.add(row);}}catch(SQLException e){throw new DatabaseOperationException("Unable to retrieve report.",e);}return rows;}
}
