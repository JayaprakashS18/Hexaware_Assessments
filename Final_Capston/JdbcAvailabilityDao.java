package com.telehealth.dao;
import com.telehealth.entity.DoctorAvailability;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcAvailabilityDao implements AvailabilityDao {
    public int insert(Connection c,DoctorAvailability a){try(PreparedStatement s=c.prepareStatement("INSERT INTO doctor_availability(doctor_id,start_at,end_at,availability_status) VALUES(?,?,?,?)",Statement.RETURN_GENERATED_KEYS)){s.setInt(1,a.getDoctorId());s.setTimestamp(2,Timestamp.valueOf(a.getStartAt()));s.setTimestamp(3,Timestamp.valueOf(a.getEndAt()));s.setString(4,a.getAvailabilityStatus());s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){if(k.next())return k.getInt(1);}}catch(SQLException e){throw new DatabaseOperationException("Unable to save availability.",e);}throw new DatabaseOperationException("Availability was not created.",null);}
    public List<DoctorAvailability> findByDoctor(Connection c,int doctorId){return list(c,"SELECT * FROM doctor_availability WHERE doctor_id="+doctorId+" ORDER BY start_at");}
    public List<DoctorAvailability> findAll(Connection c){return list(c,"SELECT * FROM doctor_availability ORDER BY start_at");}
    private List<DoctorAvailability> list(Connection c,String sql){List<DoctorAvailability> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){while(r.next()){DoctorAvailability a=new DoctorAvailability();a.setAvailabilityId(r.getInt("availability_id"));a.setDoctorId(r.getInt("doctor_id"));a.setStartAt(r.getTimestamp("start_at").toLocalDateTime());a.setEndAt(r.getTimestamp("end_at").toLocalDateTime());a.setAvailabilityStatus(r.getString("availability_status"));list.add(a);}}catch(SQLException e){throw new DatabaseOperationException("Unable to list availability.",e);}return list;}
}
