package com.telehealth.service;
import com.telehealth.dao.*;
import com.telehealth.entity.*;
import com.telehealth.exception.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
public class ConsultationService {
    private final AppointmentDao appointmentDao; private final PrescriptionDao prescriptionDao; private final InvoiceDao invoiceDao;
    private final AllergyDao allergyDao; private final MedicineDao medicineDao; private final DoctorDao doctorDao;
    private final Supplier<Connection> connectionSupplier; private final Clock clock;
    public ConsultationService(AppointmentDao appointmentDao,PrescriptionDao prescriptionDao,InvoiceDao invoiceDao,AllergyDao allergyDao,MedicineDao medicineDao,DoctorDao doctorDao,Supplier<Connection> connectionSupplier,Clock clock){
        this.appointmentDao=appointmentDao;this.prescriptionDao=prescriptionDao;this.invoiceDao=invoiceDao;this.allergyDao=allergyDao;this.medicineDao=medicineDao;this.doctorDao=doctorDao;this.connectionSupplier=connectionSupplier;this.clock=clock;
    }
    public int complete(int appointmentId,String notes,List<PrescriptionMedicine> medicines,String prescriptionInstructions){
        try(Connection c=connectionSupplier.get()){c.setAutoCommit(false);
            Appointment appointment=appointmentDao.findById(c,appointmentId).orElseThrow(()->new NotFoundException("Appointment not found: "+appointmentId));
            if(appointment.getStatus()!=AppointmentStatus.BOOKED)throw new BusinessRuleException("Only a BOOKED appointment can be completed.");
            if(notes==null||notes.isBlank())throw new ValidationException("Consultation notes are required.");
            if(medicines==null||medicines.isEmpty())throw new ValidationException("At least one medicine is required.");
            for(PrescriptionMedicine item:medicines){
                if(item.getMedicineId()<=0||item.getDosage()==null||item.getDosage().isBlank()||item.getFrequency()==null||item.getFrequency().isBlank())throw new ValidationException("Invalid prescription medicine details.");
                if(item.getDurationDays()<=0)throw new ValidationException("Medicine duration must be greater than zero.");
                Medicine medicine=medicineDao.findById(c,item.getMedicineId()).orElseThrow(()->new NotFoundException("Medicine not found: "+item.getMedicineId()));
                if(!medicine.isActive())throw new BusinessRuleException("Medicine is inactive: "+medicine.getMedicineName());
                checkAllergy(appointment.getPatientId(),medicine,c);
            }
            Prescription prescription=new Prescription();prescription.setAppointmentId(appointmentId);prescription.setPrescribedDate(LocalDate.now(clock));prescription.setInstructions(prescriptionInstructions);
            int prescriptionId=prescriptionDao.insert(c,prescription);
            for(PrescriptionMedicine item:medicines){prescriptionDao.insertMedicine(c,prescriptionId,item);}
            appointmentDao.completeWithNotes(c,appointmentId,notes);
            Doctor doctor=doctorDao.findById(c,appointment.getDoctorId()).orElseThrow(()->new NotFoundException("Doctor not found."));
            BigDecimal consultationFee=calculateConsultationFee(appointment.isFollowUp(),doctor.getConsultationFee());
            Invoice invoice=new Invoice();invoice.setAppointmentId(appointmentId);invoice.setConsultationFee(consultationFee);invoice.setCancellationFee(BigDecimal.ZERO);invoice.setTotalAmount(consultationFee);invoice.setPaymentStatus(PaymentStatus.PENDING);
            invoiceDao.insert(c,invoice);
            c.commit();return prescriptionId;
        }catch(TelehealthException e){throw e;}catch(SQLException e){throw new DatabaseOperationException("Unable to complete consultation.",e);}
    }
    private void checkAllergy(int patientId,Medicine medicine,Connection c){
        String medicineName=medicine.getMedicineName().toLowerCase(Locale.ROOT);
        for(PatientAllergy allergy:allergyDao.findByPatientId(c,patientId)){
            String allergen=allergy.getAllergenName().toLowerCase(Locale.ROOT);
            if(medicineName.contains(allergen)||allergen.contains(medicineName))
                throw new AllergyViolationException("Prescribed medicine conflicts with patient allergy: "+allergy.getAllergenName());
        }
    }
    public static BigDecimal calculateConsultationFee(boolean followUp,BigDecimal normalFee){
        return followUp?BigDecimal.ZERO:normalFee;
    }
}
