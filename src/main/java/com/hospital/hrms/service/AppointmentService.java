package com.hospital.hrms.service;

import com.hospital.hrms.dao.AppointmentDao;
import com.hospital.hrms.model.Appointment;
import com.hospital.hrms.model.LookupItem;
import javafx.collections.ObservableList;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Locale;

public class AppointmentService {
    private final AppointmentDao appointmentDao = new AppointmentDao();

    public ObservableList<LookupItem> getPatientOptions() {
        return appointmentDao.findPatientOptions();
    }

    public ObservableList<LookupItem> getDoctorOptions() {
        return appointmentDao.findDoctorOptions();
    }

    public ObservableList<String> getAppointments() {
        return appointmentDao.findAllAppointments();
    }

    public long createAppointment(LookupItem patient, LookupItem doctor, LocalDate date, LocalTime time, Integer queueNumber, String status, String notes) {
        validateAppointmentInputs(patient, doctor, date, time, status);
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setPatientId(patient.getId());
        appointment.setDoctorId(doctor.getId());
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setQueueNumber(queueNumber);
        appointment.setStatus(status.toUpperCase(Locale.ROOT));
        appointment.setNotes(notes);
        return appointmentDao.create(appointment);
    }

    public boolean updateAppointment(long appointmentId, LookupItem patient, LookupItem doctor, LocalDate date, LocalTime time, Integer queueNumber, String status, String notes) {
        validateAppointmentInputs(patient, doctor, date, time, status);
        Appointment appointment = new Appointment();
        appointment.setId(appointmentId);
        appointment.setPatientId(patient.getId());
        appointment.setDoctorId(doctor.getId());
        appointment.setAppointmentDate(date);
        appointment.setAppointmentTime(time);
        appointment.setQueueNumber(queueNumber);
        appointment.setStatus(status.toUpperCase(Locale.ROOT));
        appointment.setNotes(notes);
        return appointmentDao.update(appointment);
    }

    public boolean cancelAppointment(long appointmentId) {
        return appointmentDao.cancel(appointmentId);
    }

    public Appointment getAppointmentById(long appointmentId) {
        return appointmentDao.findById(appointmentId);
    }

    private void validateAppointmentInputs(LookupItem patient, LookupItem doctor, LocalDate date, LocalTime time, String status) {
        if (patient == null || doctor == null || date == null || time == null || status == null || status.isBlank()) {
            throw new IllegalArgumentException("Patient, doctor, date, time, and status are required.");
        }
    }

    private String generateAppointmentNo() {
        return "APT-" + System.currentTimeMillis();
    }
}
