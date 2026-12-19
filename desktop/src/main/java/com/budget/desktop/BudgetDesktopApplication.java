package com.budget.desktop;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class BudgetDesktopApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        var resource = BudgetDesktopApplication.class.getResource("/com/budget/desktop/main-view.fxml");
        if (resource == null) throw new IOException("Main view resource was not found");
        stage.setTitle("Personal & Family Budget Management");
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        stage.setScene(new Scene(FXMLLoader.load(resource), 1000, 680));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
