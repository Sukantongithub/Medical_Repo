package com.hospital.hrms.controller;

import com.hospital.hrms.model.User;
import com.hospital.hrms.service.AuthService;
import com.hospital.hrms.util.AlertUtil;
import com.hospital.hrms.util.SceneManager;
import com.hospital.hrms.util.ValidationUtil;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (!ValidationUtil.hasText(username) || !ValidationUtil.hasText(password)) {
            AlertUtil.showError("Validation error", "Username and password are required.");
            return;
        }

        authService.authenticate(username, password).ifPresentOrElse(this::openDashboard, () ->
                AlertUtil.showError("Login failed", "Invalid credentials or inactive account."));
    }

    private void openDashboard(User user) {
        try {
            SceneManager.showDashboard(user);
        } catch (RuntimeException exception) {
            AlertUtil.showError("Startup error", "Login succeeded, but the dashboard failed to open. Check the FXML or application log.");
            throw exception;
        }
    }
}
