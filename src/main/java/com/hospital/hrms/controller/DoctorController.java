package com.hospital.hrms.controller;

import com.hospital.hrms.model.Doctor;
import com.hospital.hrms.service.DoctorService;
import com.hospital.hrms.util.AlertUtil;
import com.hospital.hrms.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class DoctorController {
    @FXML
    private TextField searchField;

    @FXML
    private TextField doctorIdField;

    @FXML
    private TextField doctorCodeField;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField specializationField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextArea availabilityArea;

    @FXML
    private TextField consultationFeeField;

    @FXML
    private CheckBox activeCheckBox;

    @FXML
    private TableView<Doctor> doctorTableView;

    @FXML
    private TableColumn<Doctor, String> codeColumn;

    @FXML
    private TableColumn<Doctor, String> nameColumn;

    @FXML
    private TableColumn<Doctor, String> specializationColumn;

    @FXML
    private TableColumn<Doctor, String> phoneColumn;

    @FXML
    private TableColumn<Doctor, Double> feeColumn;

    @FXML
    private TableColumn<Doctor, Boolean> activeColumn;

    private final DoctorService doctorService = new DoctorService();

    @FXML
    private void initialize() {
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("doctorCode"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        specializationColumn.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        feeColumn.setCellValueFactory(new PropertyValueFactory<>("consultationFee"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("active"));
        refreshTable();
        doctorTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                loadForm(newValue);
            }
        });
    }

    @FXML
    private void handleSearch() {
        refreshTable();
    }

    @FXML
    private void handleSave() {
        try {
            Doctor doctor = readForm();
            String doctorIdText = doctorIdField.getText();
            if (doctorIdText == null || doctorIdText.isBlank()) {
                doctorService.createDoctor(doctor);
                AlertUtil.showInfo("Doctor saved", "Doctor created successfully.");
            } else {
                doctor.setId(Long.parseLong(doctorIdText));
                doctorService.updateDoctor(doctor);
                AlertUtil.showInfo("Doctor updated", "Doctor updated successfully.");
            }
            refreshTable();
            clearForm();
        } catch (Exception exception) {
            AlertUtil.showError("Save failed", exception.getMessage());
        }
    }

    @FXML
    private void handleDeactivate() {
        String doctorIdText = doctorIdField.getText();
        if (doctorIdText == null || doctorIdText.isBlank()) {
            AlertUtil.showError("Deactivate failed", "Select a doctor first.");
            return;
        }
        try {
            boolean deactivated = doctorService.deactivateDoctor(Long.parseLong(doctorIdText));
            if (deactivated) {
                AlertUtil.showInfo("Doctor deactivated", "Doctor marked inactive.");
                refreshTable();
                clearForm();
            }
        } catch (Exception exception) {
            AlertUtil.showError("Deactivate failed", exception.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleRefresh() {
        refreshTable();
    }

    @FXML
    private void handleBackToDashboard() {
        SceneManager.showDashboard(com.hospital.hrms.util.SessionContext.getInstance().getCurrentUser());
    }

    @FXML
    private void handleDoctorSelection() {
        Doctor selected = doctorTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadForm(selected);
        }
    }

    private void refreshTable() {
        doctorTableView.setItems(doctorService.searchDoctors(searchField.getText()));
    }

    private void clearForm() {
        doctorIdField.clear();
        doctorCodeField.clear();
        fullNameField.clear();
        specializationField.clear();
        phoneField.clear();
        emailField.clear();
        availabilityArea.clear();
        consultationFeeField.clear();
        activeCheckBox.setSelected(true);
        doctorTableView.getSelectionModel().clearSelection();
    }

    private void loadForm(Doctor doctor) {
        doctorIdField.setText(String.valueOf(doctor.getId()));
        doctorCodeField.setText(doctor.getDoctorCode());
        fullNameField.setText(doctor.getFullName());
        specializationField.setText(doctor.getSpecialization());
        phoneField.setText(doctor.getPhone());
        emailField.setText(doctor.getEmail());
        availabilityArea.setText(doctor.getAvailability());
        consultationFeeField.setText(String.valueOf(doctor.getConsultationFee()));
        activeCheckBox.setSelected(doctor.isActive());
    }

    private Doctor readForm() {
        Doctor doctor = new Doctor();
        doctor.setDoctorCode(doctorCodeField.getText());
        doctor.setFullName(fullNameField.getText());
        doctor.setSpecialization(specializationField.getText());
        doctor.setPhone(phoneField.getText());
        doctor.setEmail(emailField.getText());
        doctor.setAvailability(availabilityArea.getText());
        doctor.setConsultationFee(parseFee());
        doctor.setActive(activeCheckBox.isSelected());
        return doctor;
    }

    private double parseFee() {
        String text = consultationFeeField.getText();
        if (text == null || text.isBlank()) {
            return 0.0;
        }
        return Double.parseDouble(text.trim());
    }
}
