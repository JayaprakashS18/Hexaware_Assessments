package com.telehealth.dao;
import com.telehealth.entity.Patient;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcPatientDao implements PatientDao {
    public int insert(Connection c,Patient p){
        String sql="INSERT INTO patients(full_name,date_of_birth,gender,phone,email,address) VALUES(?,?,?,?,?,?)";
        try(PreparedStatement s=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){s.setString(1,p.getFullName());s.setDate(2,java.sql.Date.valueOf(p.getDateOfBirth()));s.setString(3,p.getGender());s.setString(4,p.getPhone());s.setString(5,p.getEmail());s.setString(6,p.getAddress());s.executeUpdate();try(ResultSet k=s.getGeneratedKeys()){if(k.next())return k.getInt(1);}}catch(SQLException e){throw new DatabaseOperationException("Unable to save patient.",e);}
        throw new DatabaseOperationException("Patient was not created.",null);
    }
    public Optional<Patient> findById(Connection c,int id){return find(c,"SELECT * FROM patients WHERE patient_id=?",id);}
    public Optional<Patient> findByPhoneOrEmail(Connection c,String phone,String email){
        try(PreparedStatement s=c.prepareStatement("SELECT * FROM patients WHERE phone=? OR email=?")){s.setString(1,phone);s.setString(2,email);try(ResultSet r=s.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new DatabaseOperationException("Unable to find patient.",e);}
    }
    public List<Patient> findAll(Connection c){List<Patient> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT * FROM patients ORDER BY patient_id");ResultSet r=s.executeQuery()){while(r.next())list.add(map(r));}catch(SQLException e){throw new DatabaseOperationException("Unable to list patients.",e);}return list;}
    private Optional<Patient> find(Connection c,String sql,Object value){try(PreparedStatement s=c.prepareStatement(sql)){if(value instanceof Integer)i(s,1,(Integer)value);try(ResultSet r=s.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new DatabaseOperationException("Unable to find patient.",e);} }
    private void i(PreparedStatement s,int i,int v)throws SQLException{s.setInt(i,v);}
    private Patient map(ResultSet r)throws SQLException{Patient p=new Patient();p.setPatientId(r.getInt("patient_id"));p.setFullName(r.getString("full_name"));p.setDateOfBirth(r.getDate("date_of_birth").toLocalDate());p.setGender(r.getString("gender"));p.setPhone(r.getString("phone"));p.setEmail(r.getString("email"));p.setAddress(r.getString("address"));Timestamp t=r.getTimestamp("created_at");if(t!=null)p.setCreatedAt(t.toLocalDateTime());return p;}
}
