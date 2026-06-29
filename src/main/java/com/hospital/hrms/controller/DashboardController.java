package com.hospital.hrms.controller;

import com.hospital.hrms.model.DashboardStats;
import com.hospital.hrms.model.User;
import com.hospital.hrms.service.DashboardService;
import com.hospital.hrms.util.AlertUtil;
import com.hospital.hrms.util.SceneManager;
import com.hospital.hrms.util.SessionContext;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

public class DashboardController {
    @FXML
    private Label welcomeLabel;

    @FXML
    private Label todayAppointmentsLabel;

    @FXML
    private Label availableBedsLabel;

    @FXML
    private Label lowStockLabel;

    @FXML
    private Label revenueLabel;

    @FXML
    private ListView<String> appointmentListView;

    @FXML
    private ListView<String> lowStockListView;

    private final DashboardService dashboardService = new DashboardService();

    @FXML
    private void initialize() {
        User currentUser = SessionContext.getInstance().getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        }
        refreshDashboard();
    }

    @FXML
    private void handleLogout() {
        SessionContext.getInstance().clear();
        SceneManager.showLogin();
    }

    @FXML
    private void handleRefresh() {
        refreshDashboard();
    }

    @FXML
    private void handleAppointments() {
        SceneManager.showAppointments();
    }

    @FXML
    private void handlePatients() {
        SceneManager.showPatients();
    }

    @FXML
    private void handleDoctors() {
        SceneManager.showDoctors();
    }

    @FXML
    private void handleBilling() {
        SceneManager.showBilling();
    }

    @FXML
    private void handleInventory() {
        SceneManager.showInventory();
    }

    @FXML
    private void handleBeds() {
        SceneManager.showBeds();
    }

    @FXML
    private void handleStaff() {
        SceneManager.showStaff();
    }

    @FXML
    private void handleReports() {
        SceneManager.showReports();
    }

    private void refreshDashboard() {
        DashboardStats stats = dashboardService.getStats();
        todayAppointmentsLabel.setText(String.valueOf(stats.getTodayAppointments()));
        availableBedsLabel.setText(String.valueOf(stats.getAvailableBeds()));
        lowStockLabel.setText(String.valueOf(stats.getLowStockItems()));
        revenueLabel.setText(String.format("₹ %.2f", stats.getTodayRevenue()));
        appointmentListView.setItems(dashboardService.getTodayAppointments());
        lowStockListView.setItems(dashboardService.getLowStockMedicineAlerts());
    }

    private void showComingSoon(String moduleName) {
        AlertUtil.showInfo(moduleName + " module", moduleName + " is not opened yet in this build.");
    }
}
