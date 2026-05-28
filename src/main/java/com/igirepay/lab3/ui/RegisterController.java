package com.igirepay.lab3.ui;

import com.igirepay.lab1.Customer;
import com.igirepay.lab2.CustomerDAO;
import com.igirepay.lab2.PinHasher;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegisterController {
    @FXML private TextField nameField, emailField, phoneField;
    @FXML private PasswordField pinField, confirmPinField;
    @FXML private Label errorLabel;

    private final CustomerDAO customerDAO = new CustomerDAO();

    @FXML
    private void handleRegister() {
        if (!pinField.getText().equals(confirmPinField.getText())) {
            errorLabel.setText("PINs do not match");
            return;
        }
        try {
            Customer customer = new Customer(0, nameField.getText(), emailField.getText(),
                    phoneField.getText(), PinHasher.hash(pinField.getText()), null);
            customerDAO.createCustomer(customer);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Registration complete. Please login.");
            goToLogin();
        } catch (Exception e) {
            errorLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void goToLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.setScene(scene);
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.showAndWait();
    }
}