package com.igirepay.lab3.ui;

import com.igirepay.lab3.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

public class ChangePinController {
    @FXML private PasswordField oldPinField, newPinField, confirmPinField;
    @FXML private Label messageLabel;

    private int customerId;
    private AuthService authService = new AuthService();

    public void setCustomerId(int id) { this.customerId = id; }

    @FXML private void changePin() {
        if (!newPinField.getText().equals(confirmPinField.getText())) {
            messageLabel.setText("New PINs do not match");
            return;
        }
        try {
            authService.changePin(customerId, oldPinField.getText(), newPinField.getText());
            messageLabel.setText("PIN changed successfully!");
        } catch (Exception e) {
            messageLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void backToDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        DashboardController controller = loader.getController();
        controller.setCustomerId(customerId);
        Stage stage = (Stage) messageLabel.getScene().getWindow();
        stage.setScene(scene);
    }
}