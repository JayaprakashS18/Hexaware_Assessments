CREATE DATABASE IF NOT EXISTS telehealth_db
CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE telehealth_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP VIEW IF EXISTS vw_appointments_per_doctor_week;
DROP VIEW IF EXISTS vw_most_prescribed_medicines;
DROP VIEW IF EXISTS vw_revenue_per_speciality;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS invoices;
DROP TABLE IF EXISTS prescription_medicines;
DROP TABLE IF EXISTS prescriptions;
DROP TABLE IF EXISTS appointments;
DROP TABLE IF EXISTS doctor_availability;
DROP TABLE IF EXISTS patient_allergies;
DROP TABLE IF EXISTS doctor_specialities;
DROP TABLE IF EXISTS medicines;
DROP TABLE IF EXISTS specialities;
DROP TABLE IF EXISTS doctors;
DROP TABLE IF EXISTS patients;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE patients (
    patient_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(15) NOT NULL,
    phone VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    address VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_patient_gender CHECK (gender IN ('Male','Female','Other'))
) ENGINE=InnoDB;

CREATE TABLE doctors (
    doctor_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    qualification VARCHAR(100) NOT NULL,
    experience_years INT NOT NULL,
    consultation_fee DECIMAL(10,2) NOT NULL,
    phone VARCHAR(15) UNIQUE,
    email VARCHAR(100) UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_doctor_experience CHECK (experience_years >= 0),
    CONSTRAINT chk_doctor_fee CHECK (consultation_fee >= 0)
) ENGINE=InnoDB;

CREATE TABLE specialities (
    speciality_id INT AUTO_INCREMENT PRIMARY KEY,
    speciality_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

CREATE TABLE doctor_specialities (
    doctor_id INT NOT NULL,
    speciality_id INT NOT NULL,
    PRIMARY KEY (doctor_id,speciality_id),
    CONSTRAINT fk_ds_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_ds_speciality FOREIGN KEY (speciality_id) REFERENCES specialities(speciality_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE patient_allergies (
    allergy_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    allergen_name VARCHAR(100) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    reaction VARCHAR(255),
    CONSTRAINT uq_patient_allergen UNIQUE (patient_id,allergen_name),
    CONSTRAINT chk_allergy_severity CHECK (severity IN ('Mild','Moderate','Severe')),
    CONSTRAINT fk_allergy_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE medicines (
    medicine_id INT AUTO_INCREMENT PRIMARY KEY,
    medicine_name VARCHAR(100) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    dosage_form VARCHAR(50) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_medicine_price CHECK (unit_price >= 0)
) ENGINE=InnoDB;

-- Follow-up flag/reference consistency is validated in the Java service layer.
CREATE TABLE appointments (
    appointment_id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    consultation_type VARCHAR(20) NOT NULL DEFAULT 'VIDEO',
    is_follow_up BOOLEAN NOT NULL DEFAULT FALSE,
    follow_up_of_appointment_id INT,
    consultation_notes TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_appointment_time CHECK (end_at > start_at),
    CONSTRAINT chk_appointment_status CHECK (status IN ('BOOKED','COMPLETED','CANCELLED')),
    CONSTRAINT chk_consultation_type CHECK (consultation_type IN ('VIDEO','AUDIO','IN_PERSON')),
        CONSTRAINT fk_appointment_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_appointment_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_appointment_followup FOREIGN KEY (follow_up_of_appointment_id)
        REFERENCES appointments(appointment_id) ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_appointment_doctor_time (doctor_id,start_at,end_at),
    INDEX idx_appointment_patient_date (patient_id,start_at),
    INDEX idx_appointment_status (status)
) ENGINE=InnoDB;

CREATE TABLE doctor_availability (
    availability_id INT AUTO_INCREMENT PRIMARY KEY,
    doctor_id INT NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    availability_status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    CONSTRAINT chk_availability_time CHECK (end_at > start_at),
    CONSTRAINT chk_availability_status CHECK (availability_status IN ('AVAILABLE','UNAVAILABLE')),
    CONSTRAINT fk_availability_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_availability_time (doctor_id,start_at,end_at)
) ENGINE=InnoDB;

CREATE TABLE prescriptions (
    prescription_id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT NOT NULL UNIQUE,
    prescribed_date DATE NOT NULL,
    instructions TEXT,
    CONSTRAINT fk_prescription_appointment FOREIGN KEY (appointment_id)
        REFERENCES appointments(appointment_id) ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE prescription_medicines (
    prescription_id INT NOT NULL,
    medicine_id INT NOT NULL,
    dosage VARCHAR(50) NOT NULL,
    frequency VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL,
    instructions VARCHAR(255),
    PRIMARY KEY (prescription_id,medicine_id),
    CONSTRAINT chk_prescription_duration CHECK (duration_days > 0),
    CONSTRAINT fk_pm_prescription FOREIGN KEY (prescription_id) REFERENCES prescriptions(prescription_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_pm_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(medicine_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE invoices (
    invoice_id INT AUTO_INCREMENT PRIMARY KEY,
    appointment_id INT NOT NULL UNIQUE,
    consultation_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    cancellation_fee DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    invoice_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_invoice_consultation_fee CHECK (consultation_fee >= 0),
    CONSTRAINT chk_invoice_cancellation_fee CHECK (cancellation_fee >= 0),
    CONSTRAINT chk_invoice_total CHECK (total_amount >= 0),
    CONSTRAINT chk_invoice_total_calculation CHECK (total_amount=consultation_fee+cancellation_fee),
    CONSTRAINT chk_invoice_payment_status CHECK (payment_status IN ('PENDING','PARTIAL','PAID')),
    CONSTRAINT fk_invoice_appointment FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_reference VARCHAR(100) UNIQUE,
    CONSTRAINT chk_payment_amount CHECK (amount > 0),
    CONSTRAINT chk_payment_method CHECK (payment_method IN ('CASH','CARD','UPI','BANK_TRANSFER')),
    CONSTRAINT fk_payment_invoice FOREIGN KEY (invoice_id) REFERENCES invoices(invoice_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    INDEX idx_payment_invoice (invoice_id)
) ENGINE=InnoDB;

INSERT INTO patients (full_name,date_of_birth,gender,phone,email,address) VALUES
('Arun Kumar','1998-04-12','Male','9000000001','arun.kumar@example.com','Chennai, Tamil Nadu'),
('Priya Raman','1995-08-23','Female','9000000002','priya.raman@example.com','Tambaram, Tamil Nadu'),
('Karthik S','2001-01-17','Male','9000000003','karthik.s@example.com','Madurai, Tamil Nadu'),
('Meena Lakshmi','1989-11-05','Female','9000000004','meena.l@example.com','Coimbatore, Tamil Nadu'),
('Vijay Anand','1978-06-30','Male','9000000005','vijay.a@example.com','Trichy, Tamil Nadu'),
('Divya M','2000-03-14','Female','9000000006','divya.m@example.com','Chennai, Tamil Nadu'),
('Rahul Dev','1992-09-09','Male','9000000007','rahul.d@example.com','Salem, Tamil Nadu'),
('Nandhini R','1985-12-19','Female','9000000008','nandhini.r@example.com','Erode, Tamil Nadu'),
('Suresh Babu','1969-02-28','Male','9000000009','suresh.b@example.com','Chennai, Tamil Nadu'),
('Aishwarya K','1997-07-07','Female','9000000010','aishwarya.k@example.com','Vellore, Tamil Nadu');

INSERT INTO doctors (full_name,qualification,experience_years,consultation_fee,phone,email,is_active) VALUES
('Dr. Anitha Rao','MBBS, MD - General Medicine',12,600.00,'9100000001','anitha.rao@clinic.example',TRUE),
('Dr. Balaji Kumar','MBBS, MD - Cardiology',15,900.00,'9100000002','balaji.kumar@clinic.example',TRUE),
('Dr. Charu Menon','MBBS, MS - Dermatology',9,700.00,'9100000003','charu.menon@clinic.example',TRUE),
('Dr. Dinesh Raj','MBBS, MS - Orthopaedics',14,800.00,'9100000004','dinesh.raj@clinic.example',TRUE),
('Dr. Farah Khan','MBBS, MD - Paediatrics',8,650.00,'9100000005','farah.khan@clinic.example',TRUE),
('Dr. Gokul Nathan','MBBS, MD - Neurology',11,1000.00,'9100000006','gokul.nathan@clinic.example',TRUE),
('Dr. Harini Devi','MBBS, MS - Gynaecology',10,750.00,'9100000007','harini.devi@clinic.example',TRUE),
('Dr. Imran Ali','MBBS, MD - Psychiatry',7,850.00,'9100000008','imran.ali@clinic.example',TRUE),
('Dr. Janani Prakash','MBBS, MD - General Medicine',6,550.00,'9100000009','janani.p@clinic.example',TRUE),
('Dr. Keshav Murthy','MBBS, MD - ENT',13,700.00,'9100000010','keshav.m@clinic.example',TRUE);

INSERT INTO specialities (speciality_name,description) VALUES
('General Medicine','Diagnosis and treatment of common adult health conditions'),
('Cardiology','Heart and cardiovascular care'),
('Dermatology','Skin, hair and nail conditions'),
('Orthopaedics','Bones, joints and musculoskeletal care'),
('Paediatrics','Medical care for infants, children and adolescents'),
('Neurology','Brain, spinal cord and nervous system care'),
('Gynaecology','Female reproductive health'),
('Psychiatry','Mental health assessment and treatment'),
('ENT','Ear, nose and throat care'),
('Diabetology','Diabetes and metabolic health');

INSERT INTO doctor_specialities (doctor_id,speciality_id) VALUES
(1,1),(1,10),(2,2),(2,10),(3,3),(4,4),(5,5),(5,1),(6,6),(7,7),
(8,8),(9,1),(9,10),(10,9),(10,1);

INSERT INTO patient_allergies (patient_id,allergen_name,severity,reaction) VALUES
(1,'Penicillin','Severe','Rash and breathing difficulty'),
(2,'Sulfonamides','Moderate','Skin rash'),
(3,'Peanuts','Severe','Swelling'),
(4,'Ibuprofen','Moderate','Stomach irritation'),
(5,'Latex','Mild','Contact rash'),
(6,'Aspirin','Moderate','Wheezing'),
(7,'Dust mites','Mild','Sneezing'),
(8,'Amoxicillin','Severe','Hives'),
(9,'Shellfish','Severe','Swelling'),
(10,'Pollen','Mild','Runny nose');

INSERT INTO medicines (medicine_name,manufacturer,dosage_form,unit_price,is_active) VALUES
('Paracetamol 500mg','ABC Pharma','Tablet',2.50,TRUE),
('Cetirizine 10mg','HealthCare Labs','Tablet',3.00,TRUE),
('Omeprazole 20mg','MedLife','Capsule',5.00,TRUE),
('Metformin 500mg','Wellness Pharma','Tablet',4.50,TRUE),
('Amlodipine 5mg','Prime Remedies','Tablet',3.50,TRUE),
('Atorvastatin 10mg','ABC Pharma','Tablet',6.00,TRUE),
('Azithromycin 500mg','MedLife','Tablet',12.00,TRUE),
('ORS Sachet','HealthCare Labs','Powder',18.00,TRUE),
('Vitamin D3 60000IU','Sun Pharma','Capsule',25.00,TRUE),
('Pantoprazole 40mg','Prime Remedies','Tablet',5.50,TRUE),
('Montelukast 10mg','Wellness Pharma','Tablet',8.00,TRUE),
('Calcium 500mg','ABC Pharma','Tablet',4.00,TRUE),
('Losartan 50mg','MedLife','Tablet',7.00,TRUE),
('Glimepiride 1mg','Prime Remedies','Tablet',3.50,TRUE),
('Clotrimazole Cream','HealthCare Labs','Cream',35.00,TRUE),
('Diclofenac Gel','Wellness Pharma','Gel',42.00,TRUE),
('Salbutamol Inhaler','ABC Pharma','Inhaler',110.00,TRUE),
('Folic Acid 5mg','MedLife','Tablet',2.00,TRUE),
('Levothyroxine 50mcg','Prime Remedies','Tablet',4.00,TRUE),
('Dextromethorphan Syrup','HealthCare Labs','Syrup',55.00,TRUE);

INSERT INTO doctor_availability (doctor_id,start_at,end_at,availability_status) VALUES
(1,'2026-11-01 09:00:00','2026-11-01 13:00:00','AVAILABLE'),
(2,'2026-11-02 09:00:00','2026-11-02 13:00:00','AVAILABLE'),
(3,'2026-11-03 10:00:00','2026-11-03 14:00:00','AVAILABLE'),
(4,'2026-11-04 09:00:00','2026-11-04 12:00:00','AVAILABLE'),
(5,'2026-11-05 09:00:00','2026-11-05 13:00:00','AVAILABLE'),
(6,'2026-11-06 10:00:00','2026-11-06 14:00:00','AVAILABLE'),
(7,'2026-11-07 09:00:00','2026-11-07 13:00:00','AVAILABLE'),
(8,'2026-11-08 10:00:00','2026-11-08 14:00:00','AVAILABLE'),
(9,'2026-11-09 09:00:00','2026-11-09 13:00:00','AVAILABLE'),
(10,'2026-11-10 09:00:00','2026-11-10 13:00:00','AVAILABLE'),
(1,'2026-11-11 09:00:00','2026-11-11 13:00:00','AVAILABLE'),
(2,'2026-11-12 09:00:00','2026-11-12 13:00:00','AVAILABLE'),
(3,'2026-11-13 10:00:00','2026-11-13 14:00:00','AVAILABLE'),
(4,'2026-11-14 09:00:00','2026-11-14 12:00:00','AVAILABLE'),
(5,'2026-11-15 09:00:00','2026-11-15 13:00:00','AVAILABLE'),
(6,'2026-11-16 10:00:00','2026-11-16 14:00:00','AVAILABLE'),
(7,'2026-11-17 09:00:00','2026-11-17 13:00:00','AVAILABLE'),
(8,'2026-11-18 10:00:00','2026-11-18 14:00:00','AVAILABLE'),
(9,'2026-11-19 09:00:00','2026-11-19 13:00:00','AVAILABLE'),
(10,'2026-11-20 09:00:00','2026-11-20 13:00:00','AVAILABLE');

INSERT INTO appointments
(patient_id,doctor_id,start_at,end_at,status,consultation_type,is_follow_up,follow_up_of_appointment_id,consultation_notes) VALUES
(1,1,'2026-11-01 09:00:00','2026-11-01 09:30:00','COMPLETED','VIDEO',FALSE,NULL,'Fever and fatigue; advised rest and hydration.'),
(2,2,'2026-11-02 09:30:00','2026-11-02 10:00:00','COMPLETED','AUDIO',FALSE,NULL,'Blood pressure review and lifestyle advice.'),
(3,3,'2026-11-03 10:00:00','2026-11-03 10:30:00','COMPLETED','VIDEO',FALSE,NULL,'Mild dermatitis; skin care discussed.'),
(4,4,'2026-11-04 09:00:00','2026-11-04 09:30:00','COMPLETED','IN_PERSON',FALSE,NULL,'Knee pain; mobility assessment completed.'),
(5,5,'2026-11-05 09:30:00','2026-11-05 10:00:00','COMPLETED','VIDEO',FALSE,NULL,'Seasonal viral symptoms; supportive care.'),
(6,6,'2026-11-06 10:00:00','2026-11-06 10:30:00','COMPLETED','VIDEO',FALSE,NULL,'Headache review; neurological examination normal.'),
(7,7,'2026-11-07 09:00:00','2026-11-07 09:30:00','COMPLETED','AUDIO',FALSE,NULL,'Routine gynaecology consultation.'),
(8,8,'2026-11-08 10:00:00','2026-11-08 10:30:00','COMPLETED','VIDEO',FALSE,NULL,'Sleep difficulty; follow-up advice provided.'),
(9,9,'2026-11-09 09:00:00','2026-11-09 09:30:00','COMPLETED','IN_PERSON',FALSE,NULL,'Diabetes review and diet counselling.'),
(10,10,'2026-11-10 09:30:00','2026-11-10 10:00:00','COMPLETED','VIDEO',FALSE,NULL,'Throat irritation; examination completed.'),
(1,1,'2026-11-11 09:30:00','2026-11-11 10:00:00','COMPLETED','VIDEO',FALSE,NULL,'General health review.'),
(2,2,'2026-11-12 09:30:00','2026-11-12 10:00:00','COMPLETED','AUDIO',FALSE,NULL,'Cardiac medication review.'),
(3,3,'2026-11-13 10:30:00','2026-11-13 11:00:00','COMPLETED','VIDEO',FALSE,NULL,'Skin condition improving.'),
(4,4,'2026-11-14 09:30:00','2026-11-14 10:00:00','COMPLETED','IN_PERSON',FALSE,NULL,'Initial orthopaedic consultation.'),
(4,4,'2026-11-18 09:30:00','2026-11-18 10:00:00','COMPLETED','IN_PERSON',TRUE,14,'Free follow-up within seven days; progress reviewed.'),
(5,5,'2026-12-22 09:00:00','2026-12-22 09:30:00','BOOKED','VIDEO',FALSE,NULL,NULL),
(6,6,'2026-12-23 10:00:00','2026-12-23 10:30:00','BOOKED','AUDIO',FALSE,NULL,NULL),
(7,7,'2026-12-24 09:00:00','2026-12-24 09:30:00','BOOKED','VIDEO',FALSE,NULL,NULL),
(8,8,'2026-11-19 10:00:00','2026-11-19 10:30:00','CANCELLED','VIDEO',FALSE,NULL,'Cancelled at short notice.'),
(9,9,'2026-11-20 09:00:00','2026-11-20 09:30:00','CANCELLED','IN_PERSON',FALSE,NULL,'Cancelled at short notice.');

INSERT INTO prescriptions (appointment_id,prescribed_date,instructions) VALUES
(1,'2026-11-01','Take medicine after food and maintain hydration.'),
(2,'2026-11-02','Monitor blood pressure regularly.'),
(3,'2026-11-03','Apply prescribed treatment as directed.'),
(4,'2026-11-04','Avoid strenuous activity for a few days.'),
(5,'2026-11-05','Rest and drink adequate fluids.'),
(6,'2026-11-06','Maintain sleep routine and review if symptoms worsen.'),
(7,'2026-11-07','Follow the dosage instructions.'),
(8,'2026-11-08','Maintain a regular sleep schedule.'),
(9,'2026-11-09','Follow diet and exercise recommendations.'),
(10,'2026-11-10','Complete the prescribed course.'),
(11,'2026-11-11','Return if symptoms persist.'),
(12,'2026-11-12','Continue monitoring as discussed.'),
(13,'2026-11-13','Avoid known skin irritants.'),
(14,'2026-11-14','Do the recommended physiotherapy exercises.'),
(15,'2026-11-18','Continue exercises; no consultation fee for this follow-up.');

INSERT INTO prescription_medicines
(prescription_id,medicine_id,dosage,frequency,duration_days,instructions) VALUES
(1,1,'500 mg','Twice daily',3,'After food'),
(1,3,'20 mg','Once daily',5,'Before breakfast'),
(2,5,'5 mg','Once daily',30,'As advised by doctor'),
(2,6,'10 mg','Once daily',30,'At night'),
(3,2,'10 mg','Once daily',5,'At night'),
(3,15,'Apply thin layer','Twice daily',7,'External use only'),
(4,16,'Apply thin layer','Three times daily',5,'External use only'),
(4,1,'500 mg','As needed',3,'After food'),
(5,1,'500 mg','Three times daily',3,'After food'),
(5,8,'One sachet','As needed',2,'Dissolve in clean water'),
(6,2,'10 mg','Once daily',5,'At night'),
(7,18,'5 mg','Once daily',30,'As directed'),
(8,3,'20 mg','Once daily',7,'Before breakfast'),
(9,4,'500 mg','Twice daily',30,'With meals'),
(9,13,'50 mg','Once daily',30,'As advised'),
(10,20,'5 ml','Three times daily',5,'Use measuring cup'),
(11,1,'500 mg','Twice daily',3,'After food'),
(12,5,'5 mg','Once daily',30,'As directed'),
(13,15,'Apply thin layer','Twice daily',7,'External use only'),
(14,1,'500 mg','As needed',3,'After food'),
(14,12,'500 mg','Once daily',14,'After food'),
(15,12,'500 mg','Once daily',14,'After food');

INSERT INTO invoices
(appointment_id,consultation_fee,cancellation_fee,total_amount,payment_status,invoice_date) VALUES
(1,600.00,0.00,600.00,'PAID','2026-11-01 09:35:00'),
(2,900.00,0.00,900.00,'PAID','2026-11-02 10:05:00'),
(3,700.00,0.00,700.00,'PAID','2026-11-03 10:35:00'),
(4,800.00,0.00,800.00,'PAID','2026-11-04 09:35:00'),
(5,650.00,0.00,650.00,'PAID','2026-11-05 10:05:00'),
(6,1000.00,0.00,1000.00,'PAID','2026-11-06 10:35:00'),
(7,750.00,0.00,750.00,'PAID','2026-11-07 09:35:00'),
(8,850.00,0.00,850.00,'PAID','2026-11-08 10:35:00'),
(9,550.00,0.00,550.00,'PAID','2026-11-09 09:35:00'),
(10,700.00,0.00,700.00,'PAID','2026-11-10 10:05:00'),
(11,600.00,0.00,600.00,'PARTIAL','2026-11-11 10:05:00'),
(12,900.00,0.00,900.00,'PARTIAL','2026-11-12 10:05:00'),
(13,700.00,0.00,700.00,'PARTIAL','2026-11-13 11:05:00'),
(14,800.00,0.00,800.00,'PARTIAL','2026-11-14 10:05:00'),
(15,0.00,0.00,0.00,'PAID','2026-11-18 10:05:00'),
(19,0.00,200.00,200.00,'PENDING','2026-11-19 10:00:00'),
(20,0.00,200.00,200.00,'PENDING','2026-11-20 09:00:00');

INSERT INTO payments (invoice_id,amount,payment_method,payment_date,payment_reference) VALUES
(1,600.00,'UPI','2026-11-01 09:40:00','PAY-2026-0001'),
(2,900.00,'CARD','2026-11-02 10:10:00','PAY-2026-0002'),
(3,700.00,'UPI','2026-11-03 10:40:00','PAY-2026-0003'),
(4,800.00,'CASH','2026-11-04 09:40:00','PAY-2026-0004'),
(5,650.00,'UPI','2026-11-05 10:10:00','PAY-2026-0005'),
(6,1000.00,'CARD','2026-11-06 10:40:00','PAY-2026-0006'),
(7,750.00,'UPI','2026-11-07 09:40:00','PAY-2026-0007'),
(8,850.00,'BANK_TRANSFER','2026-11-08 10:40:00','PAY-2026-0008'),
(9,550.00,'UPI','2026-11-09 09:40:00','PAY-2026-0009'),
(10,700.00,'CASH','2026-11-10 10:10:00','PAY-2026-0010'),
(11,300.00,'UPI','2026-11-11 10:10:00','PAY-2026-0011'),
(12,400.00,'CARD','2026-11-12 10:10:00','PAY-2026-0012'),
(13,350.00,'UPI','2026-11-13 11:10:00','PAY-2026-0013'),
(14,400.00,'CASH','2026-11-14 10:10:00','PAY-2026-0014');

CREATE VIEW vw_appointments_per_doctor_week AS
SELECT d.doctor_id,d.full_name AS doctor_name,
       YEARWEEK(a.start_at,3) AS year_week,
       COUNT(*) AS appointment_count
FROM appointments a
JOIN doctors d ON d.doctor_id=a.doctor_id
GROUP BY d.doctor_id,d.full_name,YEARWEEK(a.start_at,3);

CREATE VIEW vw_most_prescribed_medicines AS
SELECT m.medicine_id,m.medicine_name,
       COUNT(*) AS prescription_count
FROM prescription_medicines pm
JOIN medicines m ON m.medicine_id=pm.medicine_id
GROUP BY m.medicine_id,m.medicine_name;

-- Each doctor's revenue is attributed once, to the lowest-ID speciality
-- linked to that doctor, so multi-speciality doctors are not double-counted.
CREATE VIEW vw_revenue_per_speciality AS
SELECT s.speciality_id,s.speciality_name,
       COALESCE(SUM(i.total_amount),0.00) AS total_revenue
FROM specialities s
LEFT JOIN (
    SELECT doctor_id,MIN(speciality_id) AS reporting_speciality_id
    FROM doctor_specialities
    GROUP BY doctor_id
) primary_ds ON primary_ds.reporting_speciality_id=s.speciality_id
LEFT JOIN appointments a ON a.doctor_id=primary_ds.doctor_id
LEFT JOIN invoices i ON i.appointment_id=a.appointment_id
GROUP BY s.speciality_id,s.speciality_name;

SELECT 'patients' AS table_name,COUNT(*) AS row_count FROM patients
UNION ALL SELECT 'doctors',COUNT(*) FROM doctors
UNION ALL SELECT 'specialities',COUNT(*) FROM specialities
UNION ALL SELECT 'medicines',COUNT(*) FROM medicines
UNION ALL SELECT 'doctor_specialities',COUNT(*) FROM doctor_specialities
UNION ALL SELECT 'patient_allergies',COUNT(*) FROM patient_allergies
UNION ALL SELECT 'doctor_availability',COUNT(*) FROM doctor_availability
UNION ALL SELECT 'appointments',COUNT(*) FROM appointments
UNION ALL SELECT 'prescriptions',COUNT(*) FROM prescriptions
UNION ALL SELECT 'prescription_medicines',COUNT(*) FROM prescription_medicines
UNION ALL SELECT 'invoices',COUNT(*) FROM invoices
UNION ALL SELECT 'payments',COUNT(*) FROM payments;

SELECT * FROM vw_appointments_per_doctor_week ORDER BY year_week,doctor_name;
SELECT * FROM vw_most_prescribed_medicines ORDER BY prescription_count DESC,medicine_name;
SELECT * FROM vw_revenue_per_speciality ORDER BY total_revenue DESC;

-- Transaction example: record a cancellation-fee payment and update invoice status together.
START TRANSACTION;
INSERT INTO payments (invoice_id,amount,payment_method,payment_reference)
VALUES (16,200.00,'UPI','PAY-2026-CANCEL-001');
UPDATE invoices
SET payment_status = CASE
    WHEN (SELECT COALESCE(SUM(p.amount),0) FROM payments p WHERE p.invoice_id=invoices.invoice_id) >= total_amount
         THEN 'PAID'
    WHEN (SELECT COALESCE(SUM(p.amount),0) FROM payments p WHERE p.invoice_id=invoices.invoice_id) > 0
         THEN 'PARTIAL'
    ELSE 'PENDING'
END
WHERE invoice_id=16;
COMMIT;

SELECT i.invoice_id,i.appointment_id,i.total_amount,
       COALESCE(SUM(p.amount),0.00) AS amount_paid,i.payment_status
FROM invoices i
LEFT JOIN payments p ON p.invoice_id=i.invoice_id
GROUP BY i.invoice_id,i.appointment_id,i.total_amount,i.payment_status
ORDER BY i.invoice_id;
