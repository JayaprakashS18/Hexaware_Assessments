package com.telehealth.service;
import com.telehealth.dao.AvailabilityDao;
import com.telehealth.entity.DoctorAvailability;
import com.telehealth.exception.DatabaseOperationException;
import com.telehealth.exception.ValidationException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Supplier;
public class AvailabilityService {
    private final AvailabilityDao availabilityDao; private final Supplier<Connection> connectionSupplier;
    public AvailabilityService(AvailabilityDao availabilityDao,Supplier<Connection> connectionSupplier){this.availabilityDao=availabilityDao;this.connectionSupplier=connectionSupplier;}
    public int create(DoctorAvailability availability){
        if(availability.getStartAt()==null||availability.getEndAt()==null||!availability.getEndAt().isAfter(availability.getStartAt()))throw new ValidationException("Availability end time must be after start time.");
        if(!"AVAILABLE".equals(availability.getAvailabilityStatus())&&!"UNAVAILABLE".equals(availability.getAvailabilityStatus()))throw new ValidationException("Invalid availability status.");
        try(Connection c=connectionSupplier.get()){return availabilityDao.insert(c,availability);}catch(SQLException e){throw new DatabaseOperationException("Unable to create availability.",e);}
    }
    public List<DoctorAvailability> findByDoctor(int doctorId){try(Connection c=connectionSupplier.get()){return availabilityDao.findByDoctor(c,doctorId);}catch(SQLException e){throw new DatabaseOperationException("Unable to list availability.",e);}}
    public List<DoctorAvailability> findAll(){try(Connection c=connectionSupplier.get()){return availabilityDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list availability.",e);}}
}
