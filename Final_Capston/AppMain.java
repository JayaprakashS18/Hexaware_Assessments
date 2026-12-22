package com.telehealth.main;

import com.telehealth.dao.*;
import com.telehealth.entity.*;
import com.telehealth.exception.TelehealthException;
import com.telehealth.service.*;
import com.telehealth.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class AppMain {
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME=DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Scanner scanner=new Scanner(System.in);
    private final java.util.function.Supplier<Connection> connections=DBConnection::getConnection;
    private final PatientDao patientDao=new JdbcPatientDao();
    private final DoctorDao doctorDao=new JdbcDoctorDao();
    private final SpecialityDao specialityDao=new JdbcSpecialityDao();
    private final MedicineDao medicineDao=new JdbcMedicineDao();
    private final AllergyDao allergyDao=new JdbcAllergyDao();
    private final AppointmentDao appointmentDao=new JdbcAppointmentDao();
    private final PrescriptionDao prescriptionDao=new JdbcPrescriptionDao();
    private final InvoiceDao invoiceDao=new JdbcInvoiceDao();
    private final PaymentDao paymentDao=new JdbcPaymentDao();
    private final AvailabilityDao availabilityDao=new JdbcAvailabilityDao();
    private final ReportDao reportDao=new JdbcReportDao();
    private final Clock clock=Clock.systemDefaultZone();
    private final PatientService patientService=new PatientService(patientDao,connections);
    private final DoctorService doctorService=new DoctorService(doctorDao,specialityDao,connections);
    private final AppointmentService appointmentService=new AppointmentService(appointmentDao,invoiceDao,connections,clock);
    private final ConsultationService consultationService=new ConsultationService(appointmentDao,prescriptionDao,invoiceDao,allergyDao,medicineDao,doctorDao,connections,clock);
    private final PaymentService paymentService=new PaymentService(invoiceDao,paymentDao,connections,clock);
    private final AvailabilityService availabilityService=new AvailabilityService(availabilityDao,connections);
    private final ReportService reportService=new ReportService(reportDao,connections);
    private final PatientHistoryService historyService=new PatientHistoryService(patientDao,doctorDao,appointmentDao,prescriptionDao,invoiceDao,paymentDao,medicineDao,connections);

    public static void main(String[] args){new AppMain().run();}

    private void run(){
        while(true){
            printMainMenu();
            String choice=input("Choose an option");
            try{
                switch(choice){
                    case "1"->patientMenu();
                    case "2"->doctorMenu();
                    case "3"->appointmentMenu();
                    case "4"->consultationMenu();
                    case "5"->prescriptionMenu();
                    case "6"->historyMenu();
                    case "7"->invoiceMenu();
                    case "8"->paymentMenu();
                    case "9"->reportMenu();
                    case "10"->availabilityMenu();
                    case "0"->{System.out.println("Thank you for using the platform.");return;}
                    default->System.out.println("Invalid menu choice.");
                }
            }catch(TelehealthException | IllegalArgumentException e){System.out.println("Error: "+safeMessage(e));}
        }
    }

    private void printMainMenu(){
        System.out.println("\n===============================================");
        System.out.println("     TELEHEALTH APPOINTMENT & E-PRESCRIPTION");
        System.out.println("===============================================");
        System.out.println("1. Patient Management");
        System.out.println("2. Doctor Management");
        System.out.println("3. Appointment Management");
        System.out.println("4. Consultation Management");
        System.out.println("5. Prescription Management");
        System.out.println("6. Patient Medical History");
        System.out.println("7. Invoice Management");
        System.out.println("8. Payment Management");
        System.out.println("9. Reports and Analytics");
        System.out.println("10. Doctor Availability");
        System.out.println("0. Exit");
    }

    private void patientMenu(){
        while(true){System.out.println("\nPatient Management\n1. Register\n2. List\n3. View\n0. Back");String c=input("Choice");
            if(c.equals("0"))return;
            if(c.equals("1"))registerPatient();
            else if(c.equals("2"))patientService.findAll().forEach(System.out::println);
            else if(c.equals("3"))System.out.println(patientService.find(integer("Patient ID")));
            else System.out.println("Invalid choice.");}
    }
    private void registerPatient(){
        Patient p=new Patient(input("Full name"),date("Date of birth (yyyy-MM-dd)"),input("Gender (Male/Female/Other)").trim(),input("Phone"),optional("Email"),input("Address"));
        int id=patientService.register(p);System.out.println("Patient registered successfully. Patient ID: "+id);
    }

    private void doctorMenu(){
        while(true){System.out.println("\nDoctor Management\n1. Register\n2. List\n3. View\n4. Specialities\n0. Back");String c=input("Choice");
            if(c.equals("0"))return;
            if(c.equals("1"))registerDoctor();
            else if(c.equals("2"))doctorService.findAll().forEach(System.out::println);
            else if(c.equals("3"))System.out.println(doctorService.find(integer("Doctor ID")));
            else if(c.equals("4"))doctorService.specialities().forEach(System.out::println);
            else System.out.println("Invalid choice.");}
    }
    private void registerDoctor(){
        Doctor d=new Doctor(input("Full name"),input("Qualification"),integer("Experience years"),decimal("Consultation fee"),input("Phone"),optional("Email"),yesNo("Active"));
        System.out.println("Available specialities:");
        doctorService.specialities().forEach(System.out::println);
        String[] values=input("Speciality IDs (comma-separated)").split(",");
        List<Integer> ids=new ArrayList<>();
        for(String value:values){try{ids.add(Integer.parseInt(value.trim()));}catch(NumberFormatException e){throw new com.telehealth.exception.ValidationException("Invalid speciality ID.");}}
        d.setSpecialityIds(ids);int id=doctorService.register(d);System.out.println("Doctor registered successfully. Doctor ID: "+id);
    }

    private void appointmentMenu(){
        while(true){System.out.println("\nAppointment Management\n1. Book\n2. List all\n3. List for patient\n4. List for doctor\n5. View\n6. Reschedule\n7. Cancel\n0. Back");String c=input("Choice");
            if(c.equals("0"))return;
            switch(c){
                case "1"->bookAppointment();
                case "2"->appointmentService.findAll().forEach(System.out::println);
                case "3"->appointmentService.findByPatient(integer("Patient ID")).forEach(System.out::println);
                case "4"->appointmentService.findByDoctor(integer("Doctor ID")).forEach(System.out::println);
                case "5"->System.out.println(appointmentService.find(integer("Appointment ID")));
                case "6"->reschedule();
                case "7"->{appointmentService.cancel(integer("Appointment ID"));System.out.println("Appointment cancelled successfully.");}
                default->System.out.println("Invalid choice.");
            }}
    }
    private void bookAppointment(){
        Appointment a=new Appointment();a.setPatientId(integer("Patient ID"));a.setDoctorId(integer("Doctor ID"));LocalDateTime start=dateTime("Appointment date-time (yyyy-MM-dd HH:mm)");
        a.setStartAt(start);a.setEndAt(start.plusMinutes(30));a.setStatus(AppointmentStatus.BOOKED);
        a.setConsultationType(ConsultationType.valueOf(input("Consultation type (VIDEO/AUDIO/IN_PERSON)").toUpperCase(Locale.ROOT)));
        boolean follow=yesNo("Is follow-up");a.setFollowUp(follow);if(follow)a.setFollowUpOfAppointmentId(integer("Original appointment ID"));
        int id=appointmentService.book(a);System.out.println("Appointment booked successfully. Appointment ID: "+id);
    }
    private void reschedule(){int id=integer("Appointment ID");LocalDateTime start=dateTime("New date-time (yyyy-MM-dd HH:mm)");appointmentService.reschedule(id,start);System.out.println("Appointment rescheduled successfully.");}

    private void consultationMenu(){
        while(true){System.out.println("\nConsultation Management\n1. Complete appointment and issue prescription\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1"))completeConsultation();else System.out.println("Invalid choice.");}
    }
    private void completeConsultation(){
        int appointmentId=integer("Booked appointment ID");String notes=input("Consultation notes");
        System.out.println("Available medicines:");
        medicineDaoMethods().forEach(System.out::println);
        int count=integer("Number of medicines");
        List<PrescriptionMedicine> medicines=new ArrayList<>();
        for(int i=1;i<=count;i++){System.out.println("Medicine "+i);PrescriptionMedicine m=new PrescriptionMedicine();m.setMedicineId(integer("Medicine ID"));m.setDosage(input("Dosage"));m.setFrequency(input("Frequency"));m.setDurationDays(integer("Duration in days"));m.setInstructions(optional("Medicine instructions"));medicines.add(m);}
        int prescriptionId=consultationService.complete(appointmentId,notes,medicines,optional("Prescription instructions"));
        System.out.println("Consultation completed and prescription created. Prescription ID: "+prescriptionId);
    }
    private List<Medicine> medicineDaoMethods(){try(Connection c=connections.get()){return medicineDao.findAll(c);}catch(Exception e){throw new com.telehealth.exception.DatabaseOperationException("Unable to list medicines.",e);}}

    private void prescriptionMenu(){
        while(true){System.out.println("\nPrescription Management\n1. View prescription for appointment\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1"))viewPrescription();else System.out.println("Invalid choice.");}
    }
    private void viewPrescription(){try(Connection c=connections.get()){prescriptionDao.findByAppointmentId(c,integer("Appointment ID")).ifPresentOrElse(p->{System.out.println(p);p.getMedicines().forEach(m->System.out.println("Medicine ID "+m.getMedicineId()+" | "+m.getDosage()+" | "+m.getFrequency()+" | "+m.getDurationDays()+" days"));},()->System.out.println("No prescription found."));}catch(Exception e){throw new com.telehealth.exception.DatabaseOperationException("Unable to read prescription.",e);}}

    private void historyMenu(){while(true){System.out.println("\nPatient Medical History\n1. Display history\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1"))System.out.println(historyService.getHistory(integer("Patient ID")));else System.out.println("Invalid choice.");}}

    private void invoiceMenu(){while(true){System.out.println("\nInvoice Management\n1. List invoices\n2. View invoice\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1"))paymentService.findInvoices().forEach(System.out::println);else if(c.equals("2"))System.out.println(paymentService.findInvoice(integer("Invoice ID")));else System.out.println("Invalid choice.");}}

    private void paymentMenu(){
        while(true){System.out.println("\nPayment Management\n1. Record payment\n2. View payments for invoice\n3. View paid and balance\n0. Back");String c=input("Choice");if(c.equals("0"))return;
            if(c.equals("1")){Payment p=new Payment();p.setInvoiceId(integer("Invoice ID"));p.setAmount(decimal("Amount"));p.setPaymentMethod(input("Method (CASH/UPI/CARD/BANK_TRANSFER)").toUpperCase(Locale.ROOT));p.setPaymentReference(optional("Payment reference"));int id=paymentService.record(p);System.out.println("Payment recorded successfully. Payment ID: "+id);}
            else if(c.equals("2"))paymentService.findByInvoice(integer("Invoice ID")).forEach(System.out::println);
            else if(c.equals("3")){int id=integer("Invoice ID");Invoice i=paymentService.findInvoice(id);BigDecimal paid=paymentService.totalPaid(id);System.out.println("Total: ₹"+i.getTotalAmount()+" | Paid: ₹"+paid+" | Balance: ₹"+i.getTotalAmount().subtract(paid)+" | Status: "+i.getPaymentStatus());}
            else System.out.println("Invalid choice.");
        }}

    private void reportMenu(){
        while(true){System.out.println("\nReports and Analytics\n1. Appointments per doctor per week\n2. Most prescribed medicines\n3. Revenue per speciality\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1"))printTable(reportService.appointmentsPerDoctorWeek());else if(c.equals("2"))printTable(reportService.mostPrescribedMedicines());else if(c.equals("3"))printTable(reportService.revenuePerSpeciality());else System.out.println("Invalid choice.");}
    }
    private void printTable(List<Map<String,Object>> rows){if(rows.isEmpty()){System.out.println("No report data.");return;}String[] headers=rows.get(0).keySet().toArray(String[]::new);System.out.println(String.join(" | ",headers));for(Map<String,Object> row:rows){List<String> values=new ArrayList<>();for(String h:headers)values.add(String.valueOf(row.get(h)));System.out.println(String.join(" | ",values));}}

    private void availabilityMenu(){
        while(true){System.out.println("\nDoctor Availability\n1. Add availability\n2. List for doctor\n3. List all\n0. Back");String c=input("Choice");if(c.equals("0"))return;if(c.equals("1")){DoctorAvailability a=new DoctorAvailability();a.setDoctorId(integer("Doctor ID"));a.setStartAt(dateTime("Start (yyyy-MM-dd HH:mm)"));a.setEndAt(dateTime("End (yyyy-MM-dd HH:mm)"));a.setAvailabilityStatus(input("Status (AVAILABLE/UNAVAILABLE)").toUpperCase(Locale.ROOT));System.out.println("Availability ID: "+availabilityService.create(a));}else if(c.equals("2"))availabilityService.findByDoctor(integer("Doctor ID")).forEach(System.out::println);else if(c.equals("3"))availabilityService.findAll().forEach(System.out::println);else System.out.println("Invalid choice.");}
    }

    private String input(String label){while(true){System.out.print(label+": ");String s=scanner.nextLine();if(s!=null&&!s.trim().isEmpty())return s.trim();System.out.println(label+" cannot be empty.");}}
    private String optional(String label){System.out.print(label+" (optional): ");String s=scanner.nextLine();return s==null||s.trim().isEmpty()?null:s.trim();}
    private int integer(String label){while(true){try{return Integer.parseInt(input(label));}catch(NumberFormatException e){System.out.println("Enter a valid integer.");}}}
    private BigDecimal decimal(String label){while(true){try{BigDecimal v=new BigDecimal(input(label));if(v.compareTo(BigDecimal.ZERO)<0)throw new NumberFormatException();return v;}catch(NumberFormatException e){System.out.println("Enter a valid non-negative decimal.");}}}
    private LocalDate date(String label){while(true){try{return LocalDate.parse(input(label),DATE);}catch(DateTimeParseException e){System.out.println("Enter a valid date in yyyy-MM-dd format.");}}}
    private LocalDateTime dateTime(String label){while(true){try{return LocalDateTime.parse(input(label),DATETIME);}catch(DateTimeParseException e){System.out.println("Enter a valid date-time in yyyy-MM-dd HH:mm format.");}}}
    private boolean yesNo(String label){while(true){String s=input(label+" (Y/N)").trim().toUpperCase(Locale.ROOT);if(s.equals("Y")||s.equals("YES"))return true;if(s.equals("N")||s.equals("NO"))return false;System.out.println("Enter Y or N.");}}
    private String safeMessage(Exception e){String message=e.getMessage();return message==null||message.isBlank()?"An unexpected application error occurred.":message;}
}
