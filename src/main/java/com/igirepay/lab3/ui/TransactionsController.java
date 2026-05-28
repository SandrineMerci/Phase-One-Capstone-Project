package com.igirepay.lab3.ui;

import com.igirepay.lab3.TransactionService;
import com.igirepay.lab2.AccountDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.UUID;

public class TransactionsController {
    @FXML private ComboBox<String> txTypeCombo;
    @FXML private TextField accountIdField;
    @FXML private TextField amountField;
    @FXML private TextField toAccountField;
    @FXML private Label statusLabel;

    private TransactionService txService = new TransactionService();
    private AccountDAO accountDAO = new AccountDAO();
    private int customerId;

    public void setCustomerId(int id) {
        this.customerId = id;
    }

    @FXML
    private void initialize() {
        txTypeCombo.getItems().addAll("DEPOSIT", "WITHDRAWAL", "TRANSFER");
        txTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            toAccountField.setVisible("TRANSFER".equals(newVal));
        });

        accountIdField.setPromptText("Account Number (e.g., 45676543)");
        toAccountField.setPromptText("To Account Number");
    }

    @FXML
    private void executeTransaction() {
        String type = txTypeCombo.getValue();

        if (type == null) {
            statusLabel.setText(" Please select a transaction type");
            return;
        }

        String accountNumber = accountIdField.getText().trim();

        if (accountNumber.isEmpty()) {
            statusLabel.setText(" Please enter account number");
            return;
        }

        String amountText = amountField.getText().trim();
        if (amountText.isEmpty()) {
            statusLabel.setText(" Please enter amount");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                statusLabel.setText(" Amount must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            statusLabel.setText(" Invalid amount format");
            return;
        }

        String ref = UUID.randomUUID().toString();

        try {
            if ("TRANSFER".equals(type)) {
                String toAccount = toAccountField.getText().trim();
                if (toAccount.isEmpty()) {
                    statusLabel.setText(" Please enter destination account number");
                    return;
                }
                txService.transferByAccountNumber(accountNumber, toAccount, amount, ref);
                statusLabel.setText(" Transfer successful! Reference: " + ref);
            } else {
                txService.processTransactionByAccountNumber(accountNumber, amount, type, ref);
                statusLabel.setText(" " + type + " successful! Reference: " + ref);
            }


            accountIdField.clear();
            amountField.clear();
            toAccountField.clear();

        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void backToDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        DashboardController controller = loader.getController();
        controller.setCustomerId(customerId);
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.setScene(scene);
    }
}