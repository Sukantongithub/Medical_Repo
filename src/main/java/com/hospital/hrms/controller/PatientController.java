package com.hospital.hrms.controller;

import com.hospital.hrms.model.Patient;
import com.hospital.hrms.service.PatientService;
import com.hospital.hrms.util.AlertUtil;
import com.hospital.hrms.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class PatientController {
    @FXML
    private TextField searchField;

    @FXML
    private TextField patientIdField;

    @FXML
    private TextField patientCodeField;

    @FXML
    private TextField fullNameField;

    @FXML
    private DatePicker dateOfBirthPicker;

    @FXML
    private ComboBox<String> genderComboBox;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private TextArea addressArea;

    @FXML
    private TextField emergencyContactNameField;

    @FXML
    private TextField emergencyContactPhoneField;

    @FXML
    private ComboBox<String> bloodGroupComboBox;

    @FXML
    private TableView<Patient> patientTableView;

    @FXML
    private TableColumn<Patient, String> codeColumn;

    @FXML
    private TableColumn<Patient, String> nameColumn;

    @FXML
    private TableColumn<Patient, LocalDate> dobColumn;

    @FXML
    private TableColumn<Patient, String> genderColumn;

    @FXML
    private TableColumn<Patient, String> phoneColumn;

    @FXML
    private TableColumn<Patient, String> emergencyColumn;

    private final PatientService patientService = new PatientService();

    @FXML
    private void initialize() {
        genderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE", "OTHER"));
        bloodGroupComboBox.setItems(FXCollections.observableArrayList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("patientCode"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        dobColumn.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emergencyColumn.setCellValueFactory(new PropertyValueFactory<>("emergencyContactName"));
        refreshTable();
        patientTableView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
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
            Patient patient = readForm();
            String patientIdText = patientIdField.getText();
            if (patientIdText == null || patientIdText.isBlank()) {
                patientService.createPatient(patient);
                AlertUtil.showInfo("Patient saved", "Patient created successfully.");
            } else {
                patient.setId(Long.parseLong(patientIdText));
                patientService.updatePatient(patient);
                AlertUtil.showInfo("Patient updated", "Patient updated successfully.");
            }
            refreshTable();
            clearForm();
        } catch (Exception exception) {
            AlertUtil.showError("Save failed", exception.getMessage());
        }
    }

    @FXML
    private void handleDelete() {
        String patientIdText = patientIdField.getText();
        if (patientIdText == null || patientIdText.isBlank()) {
            AlertUtil.showError("Delete failed", "Select a patient first.");
            return;
        }
        try {
            boolean deleted = patientService.deletePatient(Long.parseLong(patientIdText));
            if (deleted) {
                AlertUtil.showInfo("Patient deleted", "Patient removed successfully.");
                refreshTable();
                clearForm();
            }
        } catch (Exception exception) {
            AlertUtil.showError("Delete failed", exception.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleBackToDashboard() {
        SceneManager.showDashboard(com.hospital.hrms.util.SessionContext.getInstance().getCurrentUser());
    }

    @FXML
    private void handleRefresh() {
        refreshTable();
    }

    @FXML
    private void handlePatientSelection() {
        Patient selected = patientTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadForm(selected);
        }
    }

    private void refreshTable() {
        patientTableView.setItems(patientService.searchPatients(searchField.getText()));
    }

    private void clearForm() {
        patientIdField.clear();
        patientCodeField.clear();
        fullNameField.clear();
        dateOfBirthPicker.setValue(null);
        genderComboBox.getSelectionModel().clearSelection();
        phoneField.clear();
        emailField.clear();
        addressArea.clear();
        emergencyContactNameField.clear();
        emergencyContactPhoneField.clear();
        bloodGroupComboBox.getSelectionModel().clearSelection();
        patientTableView.getSelectionModel().clearSelection();
    }

    private void loadForm(Patient patient) {
        patientIdField.setText(String.valueOf(patient.getId()));
        patientCodeField.setText(patient.getPatientCode());
        fullNameField.setText(patient.getFullName());
        dateOfBirthPicker.setValue(patient.getDateOfBirth());
        genderComboBox.getSelectionModel().select(patient.getGender());
        phoneField.setText(patient.getPhone());
        emailField.setText(patient.getEmail());
        addressArea.setText(patient.getAddress());
        emergencyContactNameField.setText(patient.getEmergencyContactName());
        emergencyContactPhoneField.setText(patient.getEmergencyContactPhone());
        bloodGroupComboBox.getSelectionModel().select(patient.getBloodGroup());
    }

    private Patient readForm() {
        Patient patient = new Patient();
        patient.setPatientCode(patientCodeField.getText());
        patient.setFullName(fullNameField.getText());
        patient.setDateOfBirth(dateOfBirthPicker.getValue());
        patient.setGender(genderComboBox.getValue());
        patient.setPhone(phoneField.getText());
        patient.setEmail(emailField.getText());
        patient.setAddress(addressArea.getText());
        patient.setEmergencyContactName(emergencyContactNameField.getText());
        patient.setEmergencyContactPhone(emergencyContactPhoneField.getText());
        patient.setBloodGroup(bloodGroupComboBox.getValue());
        return patient;
    }
}
