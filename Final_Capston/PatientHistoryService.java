package com.telehealth.service;
import com.telehealth.dao.*;
import com.telehealth.entity.*;
import com.telehealth.exception.DatabaseOperationException;
import com.telehealth.exception.NotFoundException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Supplier;
public class PatientHistoryService {
    private static final DateTimeFormatter FORMAT=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final PatientDao patientDao; private final DoctorDao doctorDao; private final AppointmentDao appointmentDao;
    private final PrescriptionDao prescriptionDao; private final InvoiceDao invoiceDao; private final PaymentDao paymentDao;
    private final MedicineDao medicineDao;
    private final Supplier<Connection> connectionSupplier;
    public PatientHistoryService(PatientDao patientDao,DoctorDao doctorDao,AppointmentDao appointmentDao,PrescriptionDao prescriptionDao,InvoiceDao invoiceDao,PaymentDao paymentDao,MedicineDao medicineDao,Supplier<Connection> connectionSupplier){
        this.patientDao=patientDao;this.doctorDao=doctorDao;this.appointmentDao=appointmentDao;this.prescriptionDao=prescriptionDao;this.invoiceDao=invoiceDao;this.paymentDao=paymentDao;this.medicineDao=medicineDao;this.connectionSupplier=connectionSupplier;
    }
    public String getHistory(int patientId){
        try(Connection c=connectionSupplier.get()){
            patientDao.findById(c,patientId).orElseThrow(()->new NotFoundException("Patient not found: "+patientId));
            StringBuilder out=new StringBuilder();
            for(Appointment a:appointmentDao.findByPatient(c,patientId)){
                String doctorName=doctorDao.findById(c,a.getDoctorId()).map(Doctor::getFullName).orElse("Unknown doctor");
                out.append("Appointment ID: ").append(a.getAppointmentId()).append(System.lineSeparator())
                   .append("Doctor: ").append(doctorName).append(System.lineSeparator())
                   .append("Date/Time: ").append(a.getStartAt().format(FORMAT)).append(System.lineSeparator())
                   .append("Consultation: ").append(a.getConsultationType()).append(" | Status: ").append(a.getStatus()).append(System.lineSeparator())
                   .append("Notes: ").append(a.getConsultationNotes()==null?"-":a.getConsultationNotes()).append(System.lineSeparator());
                prescriptionDao.findByAppointmentId(c,a.getAppointmentId()).ifPresent(p->{
                    out.append("Prescription: ").append(p.getPrescriptionId()).append(" | Instructions: ").append(p.getInstructions()==null?"-":p.getInstructions()).append(System.lineSeparator());
                    for(PrescriptionMedicine m:p.getMedicines()){
                        medicineDaoName(c,m,out);
                    }
                });
                invoiceDao.findByAppointmentId(c,a.getAppointmentId()).ifPresent(i->out.append("Invoice amount: ₹").append(i.getTotalAmount()).append(" | Payment status: ").append(i.getPaymentStatus()).append(System.lineSeparator()));
                out.append("------------------------------------------------------------").append(System.lineSeparator());
            }
            return out.length()==0?"No appointment history found.":out.toString();
        }catch(SQLException e){throw new DatabaseOperationException("Unable to read patient history.",e);}
    }
    private void medicineDaoName(Connection c,PrescriptionMedicine m,StringBuilder out){
        String name=medicineDao.findById(c,m.getMedicineId()).map(Medicine::getMedicineName).orElse("Medicine ID "+m.getMedicineId());
        out.append("  - ").append(name).append(": ").append(m.getDosage()).append(", ").append(m.getFrequency()).append(", ").append(m.getDurationDays()).append(" days").append(System.lineSeparator());
    }
}
