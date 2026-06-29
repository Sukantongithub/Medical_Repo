package com.hospital.hrms.dao;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.Doctor;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DoctorDao {

    public ObservableList<Doctor> findAll(String searchText) {
        ObservableList<Doctor> items = FXCollections.observableArrayList();
        StringBuilder sql = new StringBuilder("SELECT id, doctor_code, full_name, specialization, phone, email, availability, consultation_fee, active FROM doctors");
        boolean hasSearch = searchText != null && !searchText.isBlank();
        if (hasSearch) {
            sql.append(" WHERE doctor_code LIKE ? OR full_name LIKE ? OR specialization LIKE ? OR phone LIKE ?");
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
            throw new IllegalStateException("Failed to load doctors", exception);
        }
        return items;
    }

    public Doctor findById(long id) {
        String sql = "SELECT id, doctor_code, full_name, specialization, phone, email, availability, consultation_fee, active FROM doctors WHERE id = ?";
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
            throw new IllegalStateException("Failed to load doctor", exception);
        }
    }

    public long create(Doctor doctor) {
        String sql = "INSERT INTO doctors(doctor_code, full_name, specialization, phone, email, availability, consultation_fee, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindDoctor(preparedStatement, doctor);
            preparedStatement.executeUpdate();
            try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
                return generatedKeys.next() ? generatedKeys.getLong(1) : 0L;
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to create doctor", exception);
        }
    }

    public boolean update(Doctor doctor) {
        String sql = "UPDATE doctors SET doctor_code = ?, full_name = ?, specialization = ?, phone = ?, email = ?, availability = ?, consultation_fee = ?, active = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            bindDoctor(preparedStatement, doctor);
            preparedStatement.setLong(9, doctor.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to update doctor", exception);
        }
    }

    public boolean deactivate(long id) {
        String sql = "UPDATE doctors SET active = 0, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setLong(1, id);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to deactivate doctor", exception);
        }
    }

    private void bindDoctor(PreparedStatement preparedStatement, Doctor doctor) throws Exception {
        preparedStatement.setString(1, doctor.getDoctorCode());
        preparedStatement.setString(2, doctor.getFullName());
        preparedStatement.setString(3, doctor.getSpecialization());
        preparedStatement.setString(4, doctor.getPhone());
        preparedStatement.setString(5, doctor.getEmail());
        preparedStatement.setString(6, doctor.getAvailability());
        preparedStatement.setDouble(7, doctor.getConsultationFee());
        preparedStatement.setBoolean(8, doctor.isActive());
    }

    private Doctor mapRow(ResultSet resultSet) throws Exception {
        Doctor doctor = new Doctor();
        doctor.setId(resultSet.getLong("id"));
        doctor.setDoctorCode(resultSet.getString("doctor_code"));
        doctor.setFullName(resultSet.getString("full_name"));
        doctor.setSpecialization(resultSet.getString("specialization"));
        doctor.setPhone(resultSet.getString("phone"));
        doctor.setEmail(resultSet.getString("email"));
        doctor.setAvailability(resultSet.getString("availability"));
        doctor.setConsultationFee(resultSet.getDouble("consultation_fee"));
        doctor.setActive(resultSet.getBoolean("active"));
        return doctor;
    }
}
