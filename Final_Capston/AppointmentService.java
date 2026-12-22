package com.telehealth.service;
import com.telehealth.dao.AppointmentDao;
import com.telehealth.dao.InvoiceDao;
import com.telehealth.entity.*;
import com.telehealth.exception.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;
public class AppointmentService {
    private final AppointmentDao appointmentDao; private final InvoiceDao invoiceDao; private final Supplier<Connection> connectionSupplier; private final Clock clock;
    public AppointmentService(AppointmentDao appointmentDao,InvoiceDao invoiceDao,Supplier<Connection> connectionSupplier,Clock clock){this.appointmentDao=appointmentDao;this.invoiceDao=invoiceDao;this.connectionSupplier=connectionSupplier;this.clock=clock;}
    public int book(Appointment appointment){
        if(appointment.getStartAt()==null||appointment.getEndAt()==null)throw new ValidationException("Appointment date and time are required.");
        if(!appointment.getStartAt().plusMinutes(30).equals(appointment.getEndAt()))throw new ValidationException("Appointment duration must be exactly 30 minutes.");
        if(appointment.getStartAt().isBefore(LocalDateTime.now(clock)))throw new ValidationException("Appointment cannot be in the past.");
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            validateFollowUp(c,appointment);
            if(appointmentDao.hasConflict(c,appointment.getDoctorId(),appointment.getStartAt(),appointment.getEndAt(),null))throw new SchedulingException("Doctor already has a conflicting BOOKED appointment.");
            int id=appointmentDao.insert(c,appointment);c.commit();return id;
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to book appointment.",e);}
    }
    private void validateFollowUp(Connection c,Appointment a){
        if(!a.isFollowUp()){if(a.getFollowUpOfAppointmentId()!=null)throw new BusinessRuleException("A non-follow-up appointment cannot reference an original appointment.");return;}
        if(a.getFollowUpOfAppointmentId()==null)throw new BusinessRuleException("Follow-up must reference an original completed appointment.");
        Appointment original=appointmentDao.findById(c,a.getFollowUpOfAppointmentId()).orElseThrow(()->new NotFoundException("Original appointment not found."));
        if(original.getStatus()!=AppointmentStatus.COMPLETED)throw new BusinessRuleException("Original appointment must be COMPLETED.");
        if(original.getPatientId()!=a.getPatientId()||original.getDoctorId()!=a.getDoctorId())throw new BusinessRuleException("Follow-up must use the same patient and doctor.");
        LocalDateTime deadline=original.getStartAt().plusDays(7);
        if(a.getStartAt().isBefore(original.getStartAt())||a.getStartAt().isAfter(deadline))throw new BusinessRuleException("Follow-up must be within seven days after the original consultation.");
    }
    public void reschedule(int id,LocalDateTime start){
        LocalDateTime end=start.plusMinutes(30);
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            Appointment a=appointmentDao.findById(c,id).orElseThrow(()->new NotFoundException("Appointment not found: "+id));
            if(a.getStatus()!=AppointmentStatus.BOOKED)throw new BusinessRuleException("Only BOOKED appointments can be rescheduled.");
            if(start.isBefore(LocalDateTime.now(clock)))throw new ValidationException("Rescheduled appointment cannot be in the past.");
            if(appointmentDao.hasConflict(c,a.getDoctorId(),start,end,id))throw new SchedulingException("Doctor already has a conflicting BOOKED appointment.");
            appointmentDao.reschedule(c,id,start,end);c.commit();
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to reschedule appointment.",e);}
    }
    public void cancel(int id){
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            Appointment a=appointmentDao.findById(c,id).orElseThrow(()->new NotFoundException("Appointment not found: "+id));
            if(a.getStatus()==AppointmentStatus.COMPLETED||a.getStatus()==AppointmentStatus.CANCELLED)throw new BusinessRuleException("Completed or already cancelled appointments cannot be cancelled.");
            BigDecimal cancellationFee=calculateCancellationFee(a.getStartAt(),clock);
            appointmentDao.updateStatus(c,id,AppointmentStatus.CANCELLED);
            Invoice existing=invoiceDao.findByAppointmentId(c,id).orElse(null);
            if(existing==null){Invoice invoice=new Invoice();invoice.setAppointmentId(id);invoice.setConsultationFee(BigDecimal.ZERO);invoice.setCancellationFee(cancellationFee);invoice.setTotalAmount(cancellationFee);invoice.setPaymentStatus(PaymentStatus.PENDING);invoiceDao.insert(c,invoice);}
            else {throw new BusinessRuleException("An invoice already exists for this appointment.");}
            c.commit();
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to cancel appointment.",e);}
    }
    private long DurationHours(LocalDateTime start){return java.time.Duration.between(LocalDateTime.now(clock),start).toHours();}
    public static BigDecimal calculateCancellationFee(LocalDateTime appointmentStart,Clock clock){
        long minutes=java.time.Duration.between(LocalDateTime.now(clock),appointmentStart).toMinutes();
        return minutes<120?new BigDecimal("200.00"):BigDecimal.ZERO;
    }
    public Appointment find(int id){try(Connection c=connectionSupplier.get()){return appointmentDao.findById(c,id).orElseThrow(()->new NotFoundException("Appointment not found: "+id));}catch(SQLException e){throw new DatabaseOperationException("Unable to read appointment.",e);}}
    public List<Appointment> findAll(){try(Connection c=connectionSupplier.get()){return appointmentDao.findAll(c);}catch(SQLException e){throw new DatabaseOperationException("Unable to list appointments.",e);}}
    public List<Appointment> findByPatient(int patientId){try(Connection c=connectionSupplier.get()){return appointmentDao.findByPatient(c,patientId);}catch(SQLException e){throw new DatabaseOperationException("Unable to list patient appointments.",e);}}
    public List<Appointment> findByDoctor(int doctorId){try(Connection c=connectionSupplier.get()){return appointmentDao.findByDoctor(c,doctorId);}catch(SQLException e){throw new DatabaseOperationException("Unable to list doctor appointments.",e);}}
}
