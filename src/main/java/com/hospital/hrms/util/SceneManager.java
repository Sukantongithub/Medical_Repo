package com.hospital.hrms.util;

import com.hospital.hrms.model.User;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

public final class SceneManager {
    private static Stage stage;

    private SceneManager() {
    }

    public static void initialize(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Hospital Resource Management System");
        stage.setMinWidth(1280);
        stage.setMinHeight(800);
        fitStageToScreen();
    }

    public static void showLogin() {
        loadScene("/fxml/LoginView.fxml");
    }

    public static void showDashboard(User user) {
        SessionContext.getInstance().setCurrentUser(user);
        loadScene("/fxml/DashboardView.fxml");
    }

    public static void showAppointments() {
        loadScene("/fxml/AppointmentView.fxml");
    }

    public static void showPatients() {
        loadScene("/fxml/PatientView.fxml");
    }

    public static void showDoctors() {
        loadScene("/fxml/DoctorView.fxml");
    }

    public static void showBilling() {
        loadScene("/fxml/BillingView.fxml");
    }

    public static void showInventory() {
        loadScene("/fxml/InventoryView.fxml");
    }

    public static void showBeds() {
        loadScene("/fxml/BedsView.fxml");
    }

    public static void showStaff() {
        loadScene("/fxml/StaffView.fxml");
    }

    public static void showReports() {
        loadScene("/fxml/ReportsView.fxml");
    }

    private static void loadScene(String resource) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(resource));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(SceneManager.class.getResource("/styles/theme.css").toExternalForm());
            stage.setScene(scene);
            fitStageToScreen();
            stage.show();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load scene: " + resource, exception);
        }
    }

    private static void fitStageToScreen() {
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        stage.setX(visualBounds.getMinX());
        stage.setY(visualBounds.getMinY());
        stage.setWidth(visualBounds.getWidth());
        stage.setHeight(visualBounds.getHeight());
        stage.setMaximized(true);
    }
}
