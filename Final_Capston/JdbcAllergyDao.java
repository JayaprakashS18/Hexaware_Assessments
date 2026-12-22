package com.telehealth.dao;
import com.telehealth.entity.PatientAllergy;
import com.telehealth.exception.DatabaseOperationException;
import java.sql.*;
import java.util.*;
public class JdbcAllergyDao implements AllergyDao {
    public List<PatientAllergy> findByPatientId(Connection c,int patientId){List<PatientAllergy> list=new ArrayList<>();try(PreparedStatement s=c.prepareStatement("SELECT * FROM patient_allergies WHERE patient_id=?")){s.setInt(1,patientId);try(ResultSet r=s.executeQuery()){while(r.next()){PatientAllergy a=new PatientAllergy();a.setAllergyId(r.getInt("allergy_id"));a.setPatientId(r.getInt("patient_id"));a.setAllergenName(r.getString("allergen_name"));a.setSeverity(r.getString("severity"));a.setReaction(r.getString("reaction"));list.add(a);}}}catch(SQLException e){throw new DatabaseOperationException("Unable to read patient allergies.",e);}return list;}
}
