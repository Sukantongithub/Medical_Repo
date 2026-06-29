package com.hospital.hrms.controller;

import com.hospital.hrms.util.SceneManager;
import com.hospital.hrms.util.SessionContext;
import javafx.fxml.FXML;

public class ModuleController {
    @FXML
    private void handleBackToDashboard() {
        SceneManager.showDashboard(SessionContext.getInstance().getCurrentUser());
    }
}
