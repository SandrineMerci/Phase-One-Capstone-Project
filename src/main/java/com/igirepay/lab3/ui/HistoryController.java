package com.igirepay.lab3.ui;

import com.igirepay.lab1.Transaction;
import com.igirepay.lab2.TransactionDAO;
import com.igirepay.lab2.AccountDAO;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.List;

public class HistoryController {
    @FXML private TextField accountIdField;
    @FXML private TableView<Transaction> historyTable;
    @FXML private TableColumn<Transaction, String> colRef, colType, colStatus;
    @FXML private TableColumn<Transaction, BigDecimal> colAmount;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private Label accountInfoLabel;

    private TransactionDAO transactionDAO = new TransactionDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private int customerId;

    public void setCustomerId(int id) {
        this.customerId = id;
    }

    @FXML
    private void initialize() {
        accountIdField.setPromptText("Enter Account Number (e.g., 45676543)");
    }

    @FXML
    private void loadHistory() {
        try {
            String accountNumber = accountIdField.getText().trim();

            if (accountNumber.isEmpty()) {
                showAlert("Please enter an account number!");
                return;
            }

            int accountId = accountDAO.getAccountIdByNumber(accountNumber);

            if (accountId == -1) {
                showAlert("Account number " + accountNumber + " not found!");
                historyTable.getItems().clear();
                return;
            }


            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountId);

            if (transactions.isEmpty()) {
                showAlert("No transactions found for account: " + accountNumber);
                historyTable.getItems().clear();
                return;
            }

            historyTable.getItems().setAll(transactions);


            colRef.setCellValueFactory(new PropertyValueFactory<>("referenceId"));
            colType.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
            colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
            colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
            colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

            colStatus.setCellFactory(column -> new TableCell<Transaction, String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        if (item.startsWith("SUCCESS")) {
                            setStyle("-fx-text-fill: #4caf50; -fx-font-weight: bold;");
                        } else {
                            setStyle("-fx-text-fill: #f44336; -fx-font-weight: bold;");
                        }
                    }
                }
            });

            showInfo("Found " + transactions.size() + " transactions for account: " + accountNumber);

        } catch (Exception e) {
            showAlert("Error loading history: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.showAndWait();
    }

    @FXML
    private void backToDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        DashboardController controller = loader.getController();
        controller.setCustomerId(customerId);
        Stage stage = (Stage) historyTable.getScene().getWindow();
        stage.setScene(scene);
    }
}