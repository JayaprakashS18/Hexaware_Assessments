package com.telehealth.service;
import com.telehealth.dao.DoctorDao;
import com.telehealth.dao.SpecialityDao;
import com.telehealth.entity.Doctor;
import com.telehealth.entity.Speciality;
import com.telehealth.exception.*;
import com.telehealth.validation.ValidationRules;
import java.sql.*;
import java.util.List;
import java.util.function.Supplier;
public class DoctorService {
    private final DoctorDao doctorDao; private final SpecialityDao specialityDao; private final Supplier<Connection> connectionSupplier;
    public DoctorService(DoctorDao doctorDao,SpecialityDao specialityDao,Supplier<Connection> connectionSupplier){this.doctorDao=doctorDao;this.specialityDao=specialityDao;this.connectionSupplier=connectionSupplier;}
    public int register(Doctor doctor){
        ValidationRules.required(doctor.getFullName(),"Full name");ValidationRules.required(doctor.getQualification(),"Qualification");ValidationRules.phone(doctor.getPhone());ValidationRules.email(doctor.getEmail());ValidationRules.doctor(doctor.getExperienceYears(),doctor.getConsultationFee(),doctor.getSpecialityIds());
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            for(Integer specialityId:doctor.getSpecialityIds())if(specialityDao.findById(c,specialityId).isEmpty())throw new ValidationException("Invalid speciality selected: "+specialityId);
            int id=doctorDao.insert(c,doctor);for(Integer specialityId:doctor.getSpecialityIds())doctorDao.insertSpeciality(c,id,specialityId);c.commit();return id;
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to register doctor.",e);}
    }
    public Doctor find(int id){try(Connection c=connectionSupplier.get()){Doctor d=doctorDao.findById(c,id).orElseThrow(()->new NotFoundException("Doctor not found: "+id));d.setSpecialityIds(doctorDao.findSpecialityIds(c,id));return d;}catch(SQLException e){throw new DatabaseOperationException("Unable to read doctor.",e);}}
    public List<Doctor> findAll(){try(Connection c=connectionSupplier.get()){return doctorDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list doctors.",e);}}
    public List<Speciality> specialities(){try(Connection c=connectionSupplier.get()){return specialityDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list specialities.",e);}}
}
