package com.hospital.hrms.config;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.UserRole;
import com.hospital.hrms.util.PasswordUtil;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.stream.Collectors;

public final class DatabaseInitializer {
    private static final String SQLITE_SCHEMA_RESOURCE = "/db/schema-sqlite.sql";
    private static final String MYSQL_SCHEMA_RESOURCE = "/db/schema-mysql.sql";

    private DatabaseInitializer() {
    }

    public static void initialize() {
        runSchemaScript();
        seedDefaultData();
    }

    private static void runSchemaScript() {
        String schemaResource = isMySqlMode() ? MYSQL_SCHEMA_RESOURCE : SQLITE_SCHEMA_RESOURCE;
        try (Connection connection = ConnectionFactory.getConnection();
             Statement statement = connection.createStatement()) {
            String script = readResource(schemaResource);
            for (String sql : script.split(";")) {
                String trimmed = sql.trim();
                if (!trimmed.isEmpty()) {
                    statement.execute(trimmed);
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Database schema initialization failed", exception);
        }
    }

    private static void seedDefaultData() {
        try (Connection connection = ConnectionFactory.getConnection()) {
            if (isTableEmpty(connection, "users")) {
                try (PreparedStatement preparedStatement = connection.prepareStatement(
                        "INSERT INTO users(username, full_name, password_hash, role, active) VALUES (?, ?, ?, ?, 1)")) {
                    preparedStatement.setString(1, "admin");
                    preparedStatement.setString(2, "System Administrator");
                    preparedStatement.setString(3, PasswordUtil.hashPassword("admin123"));
                    preparedStatement.setString(4, UserRole.ADMIN.name());
                    preparedStatement.executeUpdate();
                }
            }

            if (isTableEmpty(connection, "doctors")) {
                try (PreparedStatement preparedStatement = connection.prepareStatement(
                        "INSERT INTO doctors(doctor_code, full_name, specialization, phone, availability, consultation_fee, active) VALUES (?, ?, ?, ?, ?, ?, 1)")) {
                    preparedStatement.setString(1, "DOC-001");
                    preparedStatement.setString(2, "Dr. Asha Menon");
                    preparedStatement.setString(3, "General Medicine");
                    preparedStatement.setString(4, "9000000001");
                    preparedStatement.setString(5, "Mon-Sat 10:00-14:00");
                    preparedStatement.setDouble(6, 300.00);
                    preparedStatement.executeUpdate();
                }
            }

            if (isTableEmpty(connection, "wards")) {
                try (PreparedStatement preparedStatement = connection.prepareStatement(
                        "INSERT INTO wards(ward_code, ward_name, ward_type, floor_no, active) VALUES (?, ?, ?, ?, 1)")) {
                    preparedStatement.setString(1, "WARD-GEN-01");
                    preparedStatement.setString(2, "General Ward A");
                    preparedStatement.setString(3, "GENERAL");
                    preparedStatement.setInt(4, 1);
                    preparedStatement.executeUpdate();
                }
            }

            seedBeds(connection);
            seedMedicines(connection);
            seedPatients(connection);
            seedAppointments(connection);
        } catch (Exception exception) {
            throw new IllegalStateException("Database seed initialization failed", exception);
        }
    }

    private static void seedBeds(Connection connection) throws Exception {
        if (!isTableEmpty(connection, "beds")) {
            return;
        }

        long wardId;
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT id FROM wards WHERE ward_code = ?")) {
            preparedStatement.setString(1, "WARD-GEN-01");
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    return;
                }
                wardId = resultSet.getLong(1);
            }
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO beds(ward_id, bed_no, bed_type, status) VALUES (?, ?, ?, ?)")) {
            for (int bedNumber = 1; bedNumber <= 6; bedNumber++) {
                preparedStatement.setLong(1, wardId);
                preparedStatement.setString(2, "B" + bedNumber);
                preparedStatement.setString(3, bedNumber <= 2 ? "ICU" : "GENERAL");
                preparedStatement.setString(4, bedNumber <= 2 ? "OCCUPIED" : "AVAILABLE");
                preparedStatement.addBatch();
            }
            preparedStatement.executeBatch();
        }
    }

    private static void seedMedicines(Connection connection) throws Exception {
        if (!isTableEmpty(connection, "medicines")) {
            return;
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO medicines(medicine_code, medicine_name, batch_no, expiry_date, unit_price, gst_rate, reorder_level, active) VALUES (?, ?, ?, ?, ?, ?, ?, 1)")) {
            preparedStatement.setString(1, "MED-001");
            preparedStatement.setString(2, "Paracetamol 500mg");
            preparedStatement.setString(3, "BATCH-001");
            preparedStatement.setString(4, "2027-12-31");
            preparedStatement.setDouble(5, 2.50);
            preparedStatement.setDouble(6, 5.00);
            preparedStatement.setInt(7, 100);
            preparedStatement.addBatch();

            preparedStatement.setString(1, "MED-002");
            preparedStatement.setString(2, "Amoxicillin 250mg");
            preparedStatement.setString(3, "BATCH-002");
            preparedStatement.setString(4, "2026-11-30");
            preparedStatement.setDouble(5, 8.00);
            preparedStatement.setDouble(6, 12.00);
            preparedStatement.setInt(7, 50);
            preparedStatement.addBatch();

            preparedStatement.executeBatch();
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO inventory(medicine_id, quantity_in_hand, reserved_quantity, last_stocked_at) VALUES ((SELECT id FROM medicines WHERE medicine_code = ?), ?, ?, ?)")) {
            preparedStatement.setString(1, "MED-001");
            preparedStatement.setInt(2, 140);
            preparedStatement.setInt(3, 0);
            preparedStatement.setString(4, "2026-05-01");
            preparedStatement.addBatch();

            preparedStatement.setString(1, "MED-002");
            preparedStatement.setInt(2, 24);
            preparedStatement.setInt(3, 0);
            preparedStatement.setString(4, "2026-05-01");
            preparedStatement.addBatch();

            preparedStatement.executeBatch();
        }
    }

    private static void seedPatients(Connection connection) throws Exception {
        if (!isTableEmpty(connection, "patients")) {
            return;
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO patients(patient_code, full_name, date_of_birth, gender, phone, address, emergency_contact_name, emergency_contact_phone, blood_group) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            preparedStatement.setString(1, "PAT-001");
            preparedStatement.setString(2, "Rahul Sharma");
            preparedStatement.setString(3, "1990-02-14");
            preparedStatement.setString(4, "MALE");
            preparedStatement.setString(5, "9876543210");
            preparedStatement.setString(6, "Sector 12, City");
            preparedStatement.setString(7, "Neha Sharma");
            preparedStatement.setString(8, "9876500000");
            preparedStatement.setString(9, "B+");
            preparedStatement.executeUpdate();
        }
    }

    private static void seedAppointments(Connection connection) throws Exception {
        if (hasTodayAppointment(connection) || hasAppointmentNo(connection, "APT-001")) {
            return;
        }

        long patientId = findIdByCode(connection, "patients", "patient_code", "PAT-001");
        long doctorId = findIdByCode(connection, "doctors", "doctor_code", "DOC-001");
        if (patientId == 0L || doctorId == 0L) {
            return;
        }

        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "INSERT INTO appointments(appointment_no, patient_id, doctor_id, appointment_date, appointment_time, status, queue_number, notes, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NULL)")) {
            preparedStatement.setString(1, "APT-001");
            preparedStatement.setLong(2, patientId);
            preparedStatement.setLong(3, doctorId);
            preparedStatement.setString(4, LocalDate.now().toString());
            preparedStatement.setString(5, LocalTime.of(9, 30).toString());
            preparedStatement.setString(6, "SCHEDULED");
            preparedStatement.setInt(7, 1);
            preparedStatement.setString(8, "Seeded today appointment for dashboard preview");
            preparedStatement.executeUpdate();
        }
    }

    private static long findIdByCode(Connection connection, String tableName, String codeColumn, String codeValue) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT id FROM " + tableName + " WHERE " + codeColumn + " = ?")) {
            preparedStatement.setString(1, codeValue);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        }
    }

    private static boolean hasTodayAppointment(Connection connection) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM appointments WHERE appointment_date = CURRENT_DATE");
             ResultSet resultSet = preparedStatement.executeQuery()) {
            return resultSet.next() && resultSet.getInt(1) > 0;
        }
    }

    private static boolean hasAppointmentNo(Connection connection, String appointmentNo) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(
                "SELECT COUNT(*) FROM appointments WHERE appointment_no = ?")) {
            preparedStatement.setString(1, appointmentNo);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    private static boolean isTableEmpty(Connection connection, String tableName) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement("SELECT COUNT(*) FROM " + tableName);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            return resultSet.next() && resultSet.getInt(1) == 0;
        }
    }

    private static String readResource(String resourcePath) throws IOException {
        try (InputStream inputStream = DatabaseInitializer.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing resource: " + resourcePath);
            }
            return new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))
                    .lines()
                    .collect(Collectors.joining(System.lineSeparator()));
        }
    }

    private static boolean isMySqlMode() {
        return "mysql".equalsIgnoreCase(AppConfig.get("db.mode", "sqlite"));
    }
}
