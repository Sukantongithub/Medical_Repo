package com.hospital.hrms.controller;

import com.hospital.hrms.model.Appointment;
import com.hospital.hrms.model.LookupItem;
import com.hospital.hrms.service.AppointmentService;
import com.hospital.hrms.util.AlertUtil;
import com.hospital.hrms.util.SceneManager;
import com.hospital.hrms.util.SessionContext;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentController {
    @FXML
    private ComboBox<LookupItem> patientComboBox;

    @FXML
    private ComboBox<LookupItem> doctorComboBox;

    @FXML
    private DatePicker appointmentDatePicker;

    @FXML
    private TextField appointmentTimeField;

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private Spinner<Integer> queueNumberSpinner;

    @FXML
    private TextArea notesArea;

    @FXML
    private TextField appointmentIdField;

    @FXML
    private ListView<String> appointmentListView;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    @FXML
    private Button clearButton;

    private final AppointmentService appointmentService = new AppointmentService();

    @FXML
    private void initialize() {
        statusComboBox.setItems(FXCollections.observableArrayList("SCHEDULED", "CONFIRMED", "COMPLETED", "CANCELLED"));
        queueNumberSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1));
        loadLookups();
        refreshAppointments();
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentTimeField.setText("09:00");
        statusComboBox.getSelectionModel().select("SCHEDULED");
    }

    @FXML
    private void handleSave() {
        try {
            LookupItem patient = patientComboBox.getValue();
            LookupItem doctor = doctorComboBox.getValue();
            LocalDate date = appointmentDatePicker.getValue();
            LocalTime time = LocalTime.parse(appointmentTimeField.getText().trim());
            String status = statusComboBox.getValue();
            Integer queueNumber = queueNumberSpinner.getValue();
            String notes = notesArea.getText();

            String appointmentIdText = appointmentIdField.getText();
            if (appointmentIdText == null || appointmentIdText.isBlank()) {
                appointmentService.createAppointment(patient, doctor, date, time, queueNumber, status, notes);
                AlertUtil.showInfo("Appointment saved", "Appointment has been created successfully.");
            } else {
                long appointmentId = Long.parseLong(appointmentIdText);
                appointmentService.updateAppointment(appointmentId, patient, doctor, date, time, queueNumber, status, notes);
                AlertUtil.showInfo("Appointment updated", "Appointment has been updated successfully.");
            }
            refreshAppointments();
            clearForm();
        } catch (Exception exception) {
            AlertUtil.showError("Save failed", exception.getMessage());
        }
    }

    @FXML
    private void handleCancelAppointment() {
        String appointmentIdText = appointmentIdField.getText();
        if (appointmentIdText == null || appointmentIdText.isBlank()) {
            AlertUtil.showError("Cancel failed", "Select an appointment first.");
            return;
        }

        try {
            boolean cancelled = appointmentService.cancelAppointment(Long.parseLong(appointmentIdText));
            if (cancelled) {
                AlertUtil.showInfo("Appointment cancelled", "The appointment was cancelled.");
                refreshAppointments();
                clearForm();
            } else {
                AlertUtil.showError("Cancel failed", "No appointment was updated.");
            }
        } catch (Exception exception) {
            AlertUtil.showError("Cancel failed", exception.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    @FXML
    private void handleBackToDashboard() {
        SceneManager.showDashboard(SessionContext.getInstance().getCurrentUser());
    }

    @FXML
    private void handleRefresh() {
        loadLookups();
        refreshAppointments();
    }

    @FXML
    private void handleAppointmentSelection() {
        String selected = appointmentListView.getSelectionModel().getSelectedItem();
        if (selected == null || selected.isBlank()) {
            return;
        }

        try {
            long appointmentId = Long.parseLong(selected.split(" \\| ")[0]);
            Appointment appointment = appointmentService.getAppointmentById(appointmentId);
            if (appointment == null) {
                return;
            }
            appointmentIdField.setText(String.valueOf(appointment.getId()));
            selectLookup(patientComboBox, appointment.getPatientId());
            selectLookup(doctorComboBox, appointment.getDoctorId());
            appointmentDatePicker.setValue(appointment.getAppointmentDate());
            appointmentTimeField.setText(appointment.getAppointmentTime().toString());
            statusComboBox.getSelectionModel().select(appointment.getStatus());
            queueNumberSpinner.getValueFactory().setValue(appointment.getQueueNumber() == null ? 1 : appointment.getQueueNumber());
            notesArea.setText(appointment.getNotes());
        } catch (Exception exception) {
            AlertUtil.showError("Selection failed", exception.getMessage());
        }
    }

    private void loadLookups() {
        patientComboBox.setItems(appointmentService.getPatientOptions());
        doctorComboBox.setItems(appointmentService.getDoctorOptions());
    }

    private void refreshAppointments() {
        appointmentListView.setItems(appointmentService.getAppointments());
    }

    private void clearForm() {
        appointmentIdField.clear();
        patientComboBox.getSelectionModel().clearSelection();
        doctorComboBox.getSelectionModel().clearSelection();
        appointmentDatePicker.setValue(LocalDate.now());
        appointmentTimeField.setText("09:00");
        statusComboBox.getSelectionModel().select("SCHEDULED");
        queueNumberSpinner.getValueFactory().setValue(1);
        notesArea.clear();
        appointmentListView.getSelectionModel().clearSelection();
    }

    private void selectLookup(ComboBox<LookupItem> comboBox, long id) {
        for (LookupItem item : comboBox.getItems()) {
            if (item.getId() == id) {
                comboBox.getSelectionModel().select(item);
                return;
            }
        }
    }
}
