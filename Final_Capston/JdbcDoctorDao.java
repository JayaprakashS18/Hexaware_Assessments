package com.telehealth.dao;
import com.telehealth.entity.Doctor;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcDoctorDao implements DoctorDao {
    public int insert(Connection c,Doctor d){
        String sql="INSERT INTO doctors(full_name,qualification,experience_years,consultation_fee,phone,email,is_active) VALUES(?,?,?,?,?,?,?)";
        try(PreparedStatement s=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){s.setString(1,d.getFullName());s.setString(2,d.getQualification());s.setInt(3,d.getExperienceYears());s.setBigDecimal(4,d.getConsultationFee());s.setString(5,d.getPhone());s.setString(6,d.getEmail());s.setBoolean(7,d.isActive());s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){if(k.next())return k.getInt(1);}}catch(SQLException e){throw new DatabaseOperationException("Unable to save doctor.",e);}
        throw new DatabaseOperationException("Doctor was not created.",null);
    }
    public void insertSpeciality(Connection c,int doctorId,int specialityId){try(PreparedStatement s=c.prepareStatement("INSERT INTO doctor_specialities(doctor_id,speciality_id) VALUES(?,?)")){s.setInt(1,doctorId);s.setInt(2,specialityId);s.executeUpdate();}catch(SQLException e){throw new DatabaseOperationException("Unable to link doctor speciality.",e);}}
    public Optional<Doctor> findById(Connection c,int id){try(PreparedStatement s=c.prepareStatement("SELECT * FROM doctors WHERE doctor_id=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new DatabaseOperationException("Unable to find doctor.",e);}}
    public List<Doctor> findAll(Connection c){List<Doctor> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT * FROM doctors ORDER BY doctor_id");ResultSet r=s.executeQuery()){while(r.next())list.add(map(r));}catch(SQLException e){throw new DatabaseOperationException("Unable to list doctors.",e);}return list;}
    public List<Integer> findSpecialityIds(Connection c,int doctorId){List<Integer> ids=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT speciality_id FROM doctor_specialities WHERE doctor_id=?")){s.setInt(1,doctorId);try(ResultSet r=s.executeQuery()){while(r.next())ids.add(r.getInt(1));}}catch(SQLException e){throw new DatabaseOperationException("Unable to list doctor specialities.",e);}return ids;}
    private Doctor map(ResultSet r)throws SQLException{Doctor d=new Doctor();d.setDoctorId(r.getInt("doctor_id"));d.setFullName(r.getString("full_name"));d.setQualification(r.getString("qualification"));d.setExperienceYears(r.getInt("experience_years"));d.setConsultationFee(r.getBigDecimal("consultation_fee"));d.setPhone(r.getString("phone"));d.setEmail(r.getString("email"));d.setActive(r.getBoolean("is_active"));return d;}
}
