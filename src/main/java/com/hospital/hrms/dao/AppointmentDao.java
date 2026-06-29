package com.hospital.hrms.dao;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.Appointment;
import com.hospital.hrms.model.LookupItem;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentDao {

    public ObservableList<LookupItem> findPatientOptions() {
        ObservableList<LookupItem> items = FXCollections.observableArrayList();
        String sql = "SELECT id, patient_code, full_name FROM patients ORDER BY full_name";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new LookupItem(resultSet.getLong("id"),
                        resultSet.getString("patient_code") + " - " + resultSet.getString("full_name")));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load patients", exception);
        }
        return items;
    }

    public ObservableList<LookupItem> findDoctorOptions() {
        ObservableList<LookupItem> items = FXCollections.observableArrayList();
        String sql = "SELECT id, doctor_code, full_name, specialization FROM doctors WHERE active = 1 ORDER BY full_name";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                items.add(new LookupItem(resultSet.getLong("id"),
                        resultSet.getString("doctor_code") + " - " + resultSet.getString("full_name")
                                + " (" + resultSet.getString("specialization") + ")"));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load doctors", exception);
        }
        return items;
    }

    public ObservableList<String> findAllAppointments() {
        ObservableList<String> items = FXCollections.observableArrayList();
        String sql = "SELECT a.id, a.appointment_no, a.appointment_date, a.appointment_time, a.status, a.queue_number, " +
                "p.full_name AS patient_name, d.full_name AS doctor_name, d.specialization " +
                "FROM appointments a " +
                "JOIN patients p ON p.id = a.patient_id " +
                "JOIN doctors d ON d.id = a.doctor_id " +
                "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                String queueDisplay = resultSet.getString("queue_number");
                items.add(resultSet.getLong("id") + " | "
                        + resultSet.getString("appointment_no") + " | "
                        + resultSet.getString("appointment_date") + " | "
                        + resultSet.getString("appointment_time") + " | "
                        + resultSet.getString("patient_name") + " | "
                        + resultSet.getString("doctor_name") + " | "
                        + resultSet.getString("specialization") + " | "
                        + resultSet.getString("status") + " | queue="
                        + (queueDisplay == null ? "-" : queueDisplay));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load appointments", exception);
        }
        return items;
    }

    public long create(Appointment appointment) {
        String sql = "INSERT INTO appointments(appointment_no, patient_id, doctor_id, appointment_date, appointment_time, status, queue_number, notes, created_by) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, appointment.getAppointmentNo());
            preparedStatement.setLong(2, appointment.getPatientId());
            preparedStatement.setLong(3, appointment.getDoctorId());
            preparedStatement.setDate(4, Date.valueOf(appointment.getAppointmentDate()));
            preparedStatement.setString(5, appointment.getAppointmentTime().toString());
            preparedStatement.setString(6, appointment.getStatus());
            if (appointment.getQueueNumber() == null) {
                preparedStatement.setNull(7, java.sql.Types.INTEGER);
            } else {
                preparedStatement.setInt(7, appointment.getQueueNumber());
            }
            preparedStatement.setString(8, appointment.getNotes());
            preparedStatement.setLong(9, 1L);
            preparedStatement.executeUpdate();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                return generatedKeys.next() ? generatedKeys.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create appointment", exception);
        }
    }

    public boolean update(Appointment appointment) {
        String sql = "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, appointment_time = ?, status = ?, queue_number = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, appointment.getPatientId());
            preparedStatement.setLong(2, appointment.getDoctorId());
            preparedStatement.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            preparedStatement.setString(4, appointment.getAppointmentTime().toString());
            preparedStatement.setString(5, appointment.getStatus());
            if (appointment.getQueueNumber() == null) {
                preparedStatement.setNull(6, java.sql.Types.INTEGER);
            } else {
                preparedStatement.setInt(6, appointment.getQueueNumber());
            }
            preparedStatement.setString(7, appointment.getNotes());
            preparedStatement.setLong(8, appointment.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to update appointment", exception);
        }
    }

    public boolean cancel(long appointmentId) {
        String sql = "UPDATE appointments SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, appointmentId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to cancel appointment", exception);
        }
    }

    public Appointment findById(long appointmentId) {
        String sql = "SELECT id, appointment_no, patient_id, doctor_id, appointment_date, appointment_time, status, queue_number, notes FROM appointments WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, appointmentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                Appointment appointment = new Appointment();
                appointment.setId(resultSet.getLong("id"));
                appointment.setAppointmentNo(resultSet.getString("appointment_no"));
                appointment.setPatientId(resultSet.getLong("patient_id"));
                appointment.setDoctorId(resultSet.getLong("doctor_id"));
                appointment.setAppointmentDate(LocalDate.parse(resultSet.getString("appointment_date")));
                appointment.setAppointmentTime(LocalTime.parse(resultSet.getString("appointment_time")));
                appointment.setStatus(resultSet.getString("status"));
                int queueNumber = resultSet.getInt("queue_number");
                appointment.setQueueNumber(resultSet.wasNull() ? null : queueNumber);
                appointment.setNotes(resultSet.getString("notes"));
                return appointment;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load appointment", exception);
        }
    }
}
