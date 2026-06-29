package com.hospital.hrms.dao;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.DashboardStats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardDao {
    private static final String TODAY_EXPRESSION = "CURRENT_DATE";

    public DashboardStats fetchStats() {
        long todayAppointments = fetchSingleLong("SELECT COUNT(*) FROM appointments WHERE appointment_date = " + TODAY_EXPRESSION);
        long availableBeds = fetchSingleLong("SELECT COUNT(*) FROM beds WHERE status = 'AVAILABLE'");
        long lowStockItems = fetchSingleLong("SELECT COUNT(*) FROM inventory i JOIN medicines m ON m.id = i.medicine_id WHERE i.quantity_in_hand <= m.reorder_level");
        double todayRevenue = fetchSingleDouble("SELECT COALESCE(SUM(total_amount), 0) FROM bills WHERE bill_date = " + TODAY_EXPRESSION + " AND status = 'PAID'");
        return new DashboardStats(todayAppointments, availableBeds, lowStockItems, todayRevenue);
    }

    public ObservableList<String> fetchTodayAppointments() {
        ObservableList<String> items = FXCollections.observableArrayList();
        String sql = "SELECT a.appointment_no, p.full_name AS patient_name, d.full_name AS doctor_name, a.appointment_time, a.status " +
                "FROM appointments a " +
                "JOIN patients p ON p.id = a.patient_id " +
                "JOIN doctors d ON d.id = a.doctor_id " +
                "WHERE a.appointment_date = " + TODAY_EXPRESSION + " " +
                "ORDER BY a.appointment_time";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                items.add(resultSet.getString("appointment_time") + " | "
                        + resultSet.getString("patient_name") + " | "
                        + resultSet.getString("doctor_name") + " | "
                        + resultSet.getString("status"));
            }
            if (items.isEmpty()) {
                items.add("No appointments scheduled for today.");
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load appointment summary", exception);
        }
        return items;
    }

    public ObservableList<String> fetchLowStockAlerts() {
        ObservableList<String> items = FXCollections.observableArrayList();
        String sql = "SELECT m.medicine_name, i.quantity_in_hand, m.reorder_level, m.expiry_date " +
                "FROM inventory i " +
                "JOIN medicines m ON m.id = i.medicine_id " +
                "WHERE i.quantity_in_hand <= m.reorder_level " +
                "ORDER BY i.quantity_in_hand ASC";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                items.add(resultSet.getString("medicine_name") + " | stock="
                        + resultSet.getInt("quantity_in_hand") + " | reorder="
                        + resultSet.getInt("reorder_level") + " | expiry="
                        + resultSet.getString("expiry_date"));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load stock alerts", exception);
        }
        return items;
    }

    private long fetchSingleLong(String sql) {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            return resultSet.next() ? resultSet.getLong(1) : 0L;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load dashboard statistic", exception);
        }
    }

    private double fetchSingleDouble(String sql) {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            return resultSet.next() ? resultSet.getDouble(1) : 0.0;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load dashboard statistic", exception);
        }
    }
}
