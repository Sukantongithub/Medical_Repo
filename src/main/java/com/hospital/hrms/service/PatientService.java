package com.hospital.hrms.service;

import com.hospital.hrms.dao.PatientDao;
import com.hospital.hrms.model.Patient;
import javafx.collections.ObservableList;

import java.util.Locale;

public class PatientService {
    private final PatientDao patientDao = new PatientDao();

    public ObservableList<Patient> searchPatients(String searchText) {
        return patientDao.findAll(searchText);
    }

    public Patient getPatient(long id) {
        return patientDao.findById(id);
    }

    public long createPatient(Patient patient) {
        validate(patient);
        patient.setPatientCode(normalizeCode(patient.getPatientCode()));
        return patientDao.create(patient);
    }

    public boolean updatePatient(Patient patient) {
        validate(patient);
        patient.setPatientCode(normalizeCode(patient.getPatientCode()));
        return patientDao.update(patient);
    }

    public boolean deletePatient(long id) {
        return patientDao.delete(id);
    }

    private void validate(Patient patient) {
        if (patient == null || patient.getPatientCode() == null || patient.getPatientCode().isBlank() || patient.getFullName() == null || patient.getFullName().isBlank()) {
            throw new IllegalArgumentException("Patient code and full name are required.");
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }
}
