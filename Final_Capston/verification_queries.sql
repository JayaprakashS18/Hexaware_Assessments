USE telehealth_db;

-- Table row counts
SELECT 'patients' AS table_name, COUNT(*) AS row_count FROM patients
UNION ALL SELECT 'doctors', COUNT(*) FROM doctors
UNION ALL SELECT 'specialities', COUNT(*) FROM specialities
UNION ALL SELECT 'medicines', COUNT(*) FROM medicines
UNION ALL SELECT 'doctor_specialities', COUNT(*) FROM doctor_specialities
UNION ALL SELECT 'patient_allergies', COUNT(*) FROM patient_allergies
UNION ALL SELECT 'doctor_availability', COUNT(*) FROM doctor_availability
UNION ALL SELECT 'appointments', COUNT(*) FROM appointments
UNION ALL SELECT 'prescriptions', COUNT(*) FROM prescriptions
UNION ALL SELECT 'prescription_medicines', COUNT(*) FROM prescription_medicines
UNION ALL SELECT 'invoices', COUNT(*) FROM invoices
UNION ALL SELECT 'payments', COUNT(*) FROM payments;

-- Foreign keys
SELECT TABLE_NAME, CONSTRAINT_NAME, REFERENCED_TABLE_NAME
FROM information_schema.REFERENTIAL_CONSTRAINTS
WHERE CONSTRAINT_SCHEMA = 'telehealth_db'
ORDER BY TABLE_NAME, CONSTRAINT_NAME;

-- Views
SELECT TABLE_NAME, TABLE_TYPE
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'telehealth_db'
  AND TABLE_NAME IN (
    'vw_appointments_per_doctor_week',
    'vw_most_prescribed_medicines',
    'vw_revenue_per_speciality'
  )
ORDER BY TABLE_NAME;

SELECT * FROM vw_appointments_per_doctor_week ORDER BY year_week, doctor_name;
SELECT * FROM vw_most_prescribed_medicines ORDER BY prescription_count DESC, medicine_name;
SELECT * FROM vw_revenue_per_speciality ORDER BY total_revenue DESC;
