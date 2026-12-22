package com.telehealth.dao;
import com.telehealth.entity.Medicine;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcMedicineDao implements MedicineDao {
    public List<Medicine> findAll(Connection c){List<Medicine> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT * FROM medicines WHERE is_active=TRUE ORDER BY medicine_id");ResultSet r=s.executeQuery()){while(r.next())list.add(map(r));}catch(SQLException e){throw new DatabaseOperationException("Unable to list medicines.",e);}return list;}
    public Optional<Medicine> findById(Connection c,int id){try(PreparedStatement s=c.prepareStatement("SELECT * FROM medicines WHERE medicine_id=?")){s.setInt(1,id);try(ResultSet r=s.executeQuery()){return r.next()?Optional.of(map(r)):Optional.empty();}}catch(SQLException e){throw new DatabaseOperationException("Unable to find medicine.",e);}}
    private Medicine map(ResultSet r)throws SQLException{Medicine m=new Medicine();m.setMedicineId(r.getInt("medicine_id"));m.setMedicineName(r.getString("medicine_name"));m.setManufacturer(r.getString("manufacturer"));m.setDosageForm(r.getString("dosage_form"));m.setUnitPrice(r.getBigDecimal("unit_price"));m.setActive(r.getBoolean("is_active"));return m;}
}
