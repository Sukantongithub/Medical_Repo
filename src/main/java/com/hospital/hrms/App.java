package com.hospital.hrms;

import com.hospital.hrms.config.DatabaseInitializer;
import com.hospital.hrms.util.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        DatabaseInitializer.initialize();
        SceneManager.initialize(stage);
        SceneManager.showLogin();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
