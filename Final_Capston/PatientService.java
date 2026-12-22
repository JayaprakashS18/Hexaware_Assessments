package com.telehealth.service;
import com.telehealth.dao.PatientDao;
import com.telehealth.entity.Patient;
import com.telehealth.exception.*;
import com.telehealth.validation.ValidationRules;
import java.sql.*;
import java.util.List;
import java.util.function.Supplier;
public class PatientService {
    private final PatientDao patientDao;
    private final Supplier<Connection> connectionSupplier;
    public PatientService(PatientDao patientDao,Supplier<Connection> connectionSupplier){this.patientDao=patientDao;this.connectionSupplier=connectionSupplier;}
    public int register(Patient patient){
        ValidationRules.required(patient.getFullName(),"Full name");ValidationRules.phone(patient.getPhone());ValidationRules.email(patient.getEmail());ValidationRules.required(patient.getAddress(),"Address");ValidationRules.patient(patient.getDateOfBirth(),patient.getGender());
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            if(patientDao.findByPhoneOrEmail(c,patient.getPhone(),patient.getEmail()==null?"":patient.getEmail()).isPresent())throw new ValidationException("A patient with the same phone or email already exists.");
            int id=patientDao.insert(c,patient);c.commit();return id;
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to register patient.",e);}
    }
    public Patient find(int id){try(Connection c=connectionSupplier.get()){return patientDao.findById(c,id).orElseThrow(()->new NotFoundException("Patient not found: "+id));}catch(SQLException e){throw new DatabaseOperationException("Unable to read patient.",e);}}
    public List<Patient> findAll(){try(Connection c=connectionSupplier.get()){return patientDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list patients.",e);}}
}
