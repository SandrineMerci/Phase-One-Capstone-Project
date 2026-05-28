package com.igirepay.lab3.ui;

import com.igirepay.lab3.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField emailField;
    @FXML private PasswordField pinField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

   @FXML
   private void handleLogin() {
       String email = emailField.getText();
       String pin = pinField.getText();
       try {
           int customerId = authService.authenticate(email, pin);
           if (customerId != -1) {
               FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
               Scene scene = new Scene(loader.load());

               scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

               DashboardController controller = loader.getController();
               controller.setCustomerId(customerId);

               Stage stage = (Stage) emailField.getScene().getWindow();
               stage.setScene(scene);
           } else {
               errorLabel.setText("Invalid email or PIN");
           }
       } catch (Exception e) {
           errorLabel.setText("Navigation error: " + e.getClass().getSimpleName() + " - " + e.getMessage());
           e.printStackTrace();
       }
   }

    @FXML
    private void showRegister() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        Stage stage = (Stage) emailField.getScene().getWindow();
        stage.setScene(scene);
    }
}
