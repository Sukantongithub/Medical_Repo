package com.hospital.hrms.service;

import com.hospital.hrms.dao.DoctorDao;
import com.hospital.hrms.model.Doctor;
import javafx.collections.ObservableList;

import java.util.Locale;

public class DoctorService {
    private final DoctorDao doctorDao = new DoctorDao();

    public ObservableList<Doctor> searchDoctors(String searchText) {
        return doctorDao.findAll(searchText);
    }

    public Doctor getDoctor(long id) {
        return doctorDao.findById(id);
    }

    public long createDoctor(Doctor doctor) {
        validate(doctor);
        doctor.setDoctorCode(doctor.getDoctorCode().trim().toUpperCase(Locale.ROOT));
        doctor.setActive(true);
        return doctorDao.create(doctor);
    }

    public boolean updateDoctor(Doctor doctor) {
        validate(doctor);
        doctor.setDoctorCode(doctor.getDoctorCode().trim().toUpperCase(Locale.ROOT));
        return doctorDao.update(doctor);
    }

    public boolean deactivateDoctor(long id) {
        return doctorDao.deactivate(id);
    }

    private void validate(Doctor doctor) {
        if (doctor == null || doctor.getDoctorCode() == null || doctor.getDoctorCode().isBlank() || doctor.getFullName() == null || doctor.getFullName().isBlank() || doctor.getSpecialization() == null || doctor.getSpecialization().isBlank()) {
            throw new IllegalArgumentException("Doctor code, name, and specialization are required.");
        }
    }
}
