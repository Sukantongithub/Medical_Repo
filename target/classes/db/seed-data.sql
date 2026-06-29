INSERT INTO wards(ward_code, ward_name, ward_type, floor_no, active) VALUES
('WARD-GEN-01', 'General Ward A', 'GENERAL', 1, 1);

INSERT INTO doctors(doctor_code, full_name, specialization, phone, email, availability, consultation_fee, active) VALUES
('DOC-001', 'Dr. Asha Menon', 'General Medicine', '9000000001', 'asha@example.com', 'Mon-Sat 10:00-14:00', 300.00, 1),
('DOC-002', 'Dr. Vikram Rao', 'Pediatrics', '9000000002', 'vikram@example.com', 'Mon-Fri 14:00-18:00', 400.00, 1);

INSERT INTO patients(patient_code, full_name, date_of_birth, gender, phone, address, emergency_contact_name, emergency_contact_phone, blood_group) VALUES
('PAT-001', 'Rahul Sharma', '1990-02-14', 'MALE', '9876543210', 'Sector 12, City', 'Neha Sharma', '9876500000', 'B+');

INSERT INTO medicines(medicine_code, medicine_name, batch_no, expiry_date, unit_price, gst_rate, reorder_level, active) VALUES
('MED-001', 'Paracetamol 500mg', 'BATCH-001', '2027-12-31', 2.50, 5.00, 100, 1),
('MED-002', 'Amoxicillin 250mg', 'BATCH-002', '2026-11-30', 8.00, 12.00, 50, 1);
