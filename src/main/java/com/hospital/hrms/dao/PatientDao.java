package com.hospital.hrms.dao;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.Patient;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class PatientDao {

    public ObservableList<Patient> findAll(String searchText) {
        ObservableList<Patient> items = FXCollections.observableArrayList();
        StringBuilder sql = new StringBuilder(
                "SELECT id, patient_code, full_name, date_of_birth, gender, phone, email, address, emergency_contact_name, emergency_contact_phone, blood_group FROM patients");
        boolean hasSearch = searchText != null && !searchText.isBlank();
        if (hasSearch) {
            sql.append(" WHERE patient_code LIKE ? OR full_name LIKE ? OR phone LIKE ? OR emergency_contact_phone LIKE ?");
        }
        sql.append(" ORDER BY full_name ASC");

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql.toString())) {
            if (hasSearch) {
                String pattern = "%" + searchText.trim() + "%";
                for (int index = 1; index <= 4; index++) {
                    preparedStatement.setString(index, pattern);
                }
            }
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapRow(resultSet));
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load patients", exception);
        }
        return items;
    }

    public Patient findById(long id) {
        String sql = "SELECT id, patient_code, full_name, date_of_birth, gender, phone, email, address, emergency_contact_name, emergency_contact_phone, blood_group FROM patients WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRow(resultSet);
                }
                return null;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load patient", exception);
        }
    }

    public long create(Patient patient) {
        String sql = "INSERT INTO patients(patient_code, full_name, date_of_birth, gender, phone, email, address, emergency_contact_name, emergency_contact_phone, blood_group) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindPatient(preparedStatement, patient);
            preparedStatement.executeUpdate();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                return generatedKeys.next() ? generatedKeys.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create patient", exception);
        }
    }

    public boolean update(Patient patient) {
        String sql = "UPDATE patients SET patient_code = ?, full_name = ?, date_of_birth = ?, gender = ?, phone = ?, email = ?, address = ?, emergency_contact_name = ?, emergency_contact_phone = ?, blood_group = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            bindPatient(preparedStatement, patient);
            preparedStatement.setLong(11, patient.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to update patient", exception);
        }
    }

    public boolean delete(long id) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to delete patient", exception);
        }
    }

    private void bindPatient(PreparedStatement preparedStatement, Patient patient) throws Exception {
        preparedStatement.setString(1, patient.getPatientCode());
        preparedStatement.setString(2, patient.getFullName());
        if (patient.getDateOfBirth() == null) {
            preparedStatement.setNull(3, java.sql.Types.DATE);
        } else {
            preparedStatement.setDate(3, Date.valueOf(patient.getDateOfBirth()));
        }
        preparedStatement.setString(4, patient.getGender());
        preparedStatement.setString(5, patient.getPhone());
        preparedStatement.setString(6, patient.getEmail());
        preparedStatement.setString(7, patient.getAddress());
        preparedStatement.setString(8, patient.getEmergencyContactName());
        preparedStatement.setString(9, patient.getEmergencyContactPhone());
        preparedStatement.setString(10, patient.getBloodGroup());
    }

    private Patient mapRow(ResultSet resultSet) throws Exception {
        Patient patient = new Patient();
        patient.setId(resultSet.getLong("id"));
        patient.setPatientCode(resultSet.getString("patient_code"));
        patient.setFullName(resultSet.getString("full_name"));
        patient.setDateOfBirth(parseDateOfBirth(resultSet.getString("date_of_birth")));
        patient.setGender(resultSet.getString("gender"));
        patient.setPhone(resultSet.getString("phone"));
        patient.setEmail(resultSet.getString("email"));
        patient.setAddress(resultSet.getString("address"));
        patient.setEmergencyContactName(resultSet.getString("emergency_contact_name"));
        patient.setEmergencyContactPhone(resultSet.getString("emergency_contact_phone"));
        patient.setBloodGroup(resultSet.getString("blood_group"));
        return patient;
    }

    private LocalDate parseDateOfBirth(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }

        String value = rawValue.trim();
        if (value.matches("\\d+")) {
            long epochValue = Long.parseLong(value);
            long epochMillis = value.length() <= 10 ? epochValue * 1000L : epochValue;
            return Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        }

        return LocalDate.parse(value);
    }
}
