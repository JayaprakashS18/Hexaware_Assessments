package com.telehealth.dao;
import com.telehealth.entity.Speciality;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcSpecialityDao implements SpecialityDao {
    public List<Speciality> findAll(Connection c){List<Speciality> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT * FROM specialities ORDER BY speciality_id");ResultSet r=s.executeQuery()){while(r.next())list.add(map(r));}catch(SQLException e){throw new DatabaseOperationException("Unable to list specialities.",e);}return list;}
    public Optional<Speciality> findById(Connection c,int id){try(PreparedStatement s=c.prepareStatement("SELECT * FROM specialities WHERE speciality_id=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new DatabaseOperationException("Unable to find speciality.",e);}}
    private Speciality map(ResultSet r)throws SQLException{return new Speciality(r.getInt("speciality_id"),r.getString("speciality_name"),r.getString("description"));}
}
