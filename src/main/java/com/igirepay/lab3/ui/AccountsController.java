package com.igirepay.lab3.ui;

import com.igirepay.lab1.Account;
import com.igirepay.lab2.AccountDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class AccountsController {
    @FXML private ComboBox<String> accountTypeCombo;
    @FXML private TextField initialBalanceField;
    @FXML private ListView<String> accountsListView;

    private int customerId;
    private AccountDAO accountDAO = new AccountDAO();

    public void setCustomerId(int id) {
        this.customerId = id;
        refreshAccounts();
    }

    @FXML
    private void initialize() {
        accountTypeCombo.getItems().addAll("WALLET", "SAVINGS");
    }

    @FXML
    private void createAccount() {
        try {
            String type = accountTypeCombo.getValue();
            if (type == null) {
                showAlert("Please select an account type!");
                return;
            }

            String balanceText = initialBalanceField.getText();
            if (balanceText.isEmpty()) {
                showAlert("Please enter initial balance!");
                return;
            }

            BigDecimal balance = new BigDecimal(balanceText);
            if (balance.compareTo(BigDecimal.ZERO) < 0) {
                showAlert("Balance cannot be negative!");
                return;
            }

            accountDAO.createAccount(customerId, type, balance);
            refreshAccounts();
            initialBalanceField.clear();
            showAlert("✅ Account created successfully!", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            showAlert("Error creating account: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteAccount() {
        String selected = accountsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Please select an account to delete!", Alert.AlertType.WARNING);
            return;
        }

        try {

            String accountNumber = extractAccountNumber(selected);
            if (accountNumber == null) {
                showAlert("Could not extract account number!", Alert.AlertType.ERROR);
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Are you sure you want to delete account " + accountNumber + "?",
                    ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirm Deletion");
            confirm.setHeaderText("Delete Account");

            if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {

                int accountId = accountDAO.getAccountIdByNumber(accountNumber);
                if (accountId != -1) {
                    accountDAO.deleteAccount(accountId);
                    refreshAccounts();
                    showAlert("✅ Account " + accountNumber + " deleted successfully!", Alert.AlertType.INFORMATION);
                } else {
                    showAlert("Account not found!", Alert.AlertType.ERROR);
                }
            }

        } catch (Exception e) {
            showAlert("Error deleting account: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }


    private String extractAccountNumber(String displayText) {
        try {
            if (displayText.contains("Account #:")) {
                int start = displayText.indexOf("Account #:") + 10;
                int end = displayText.indexOf(" |", start);
                if (end == -1) {
                    end = displayText.length();
                }
                return displayText.substring(start, end).trim();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void refreshAccounts() {
        try {
            accountsListView.getItems().clear();
            List<Account> accounts = accountDAO.getAccountsByCustomer(customerId);

            if (accounts.isEmpty()) {
                accountsListView.getItems().add("No accounts found. Create one!");
            } else {
                for (Account acc : accounts) {
                    accountsListView.getItems().add(
                            acc.getClass().getSimpleName() +
                                    " | Account #: " + acc.getAccountNumber() +
                                    " | Balance: $" + acc.getBalance()
                    );
                }
            }
        } catch (Exception e) {
            showAlert("DB error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String msg) {
        showAlert(msg, Alert.AlertType.ERROR);
    }

    private void showAlert(String msg, Alert.AlertType type) {
        Alert alert = new Alert(type, msg, ButtonType.OK);
        alert.showAndWait();
    }

    @FXML
    private void backToDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        DashboardController controller = loader.getController();
        controller.setCustomerId(customerId);
        Stage stage = (Stage) accountsListView.getScene().getWindow();
        stage.setScene(scene);
    }
}