package com.budget.desktop;

import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.util.Map;

public class AuthController {
    @FXML private TextField loginEmail;
    @FXML private PasswordField loginPassword;
    @FXML private TextField registerName;
    @FXML private TextField registerEmail;
    @FXML private PasswordField registerPassword;
    @FXML private Label status;
    @FXML private Button loginButton;
    @FXML private Button registerButton;
    private final ObjectMapper json = new ObjectMapper();

    @FXML
    private void login() {
        submit(loginButton, "/api/auth/login", Map.of("email", loginEmail.getText().trim(), "password", loginPassword.getText()), "Signing in...");
    }

    @FXML
    private void register() {
        submit(registerButton, "/api/auth/register", Map.of(
                "displayName", registerName.getText().trim(),
                "email", registerEmail.getText().trim(),
                "password", registerPassword.getText()), "Creating account...");
    }

    private void submit(Button button, String endpoint, Map<String, String> body, String progress) {
        button.setDisable(true);
        status.setText(progress);
        ApiClient.post(endpoint, body).whenComplete((response, error) -> Platform.runLater(() -> {
            button.setDisable(false);
            if (error != null) {
                status.setText("Can't reach the API. Check that the backend is running on localhost:8080.");
                return;
            }
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                try {
                    var result = json.readTree(response.body());
                    ApiClient.setAccessToken(result.path("accessToken").asText());
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/budget/desktop/dashboard-view.fxml"));
                    Parent dashboard = loader.load();
                    loader.<DashboardController>getController().setDisplayName(result.path("displayName").asText());
                    ((Stage) loginButton.getScene().getWindow()).getScene().setRoot(dashboard);
                } catch (Exception parseError) {
                    status.setText("Signed in, but the dashboard could not be opened: " + parseError.getMessage());
                }
            } else {
                String message;
                try { message = json.readTree(response.body()).path("detail").asText(); }
                catch (Exception ignored) { message = "Check your details and try again."; }
                if (message.isBlank()) message = "Check your details and try again.";
                status.setText(message);
            }
        }));
    }
}
