package com.igirepay.lab3.ui;

import com.igirepay.lab1.Transaction;
import com.igirepay.lab2.AccountDAO;
import com.igirepay.lab2.TransactionDAO;
import com.igirepay.lab3.CSVExporter;
import com.igirepay.lab3.ReportService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ReportsController {
    @FXML private TextField accountIdField;
    @FXML private DatePicker datePicker;
    @FXML private TextArea reportArea;

    private ReportService reportService = new ReportService();
    private TransactionDAO transactionDAO = new TransactionDAO();
    private AccountDAO accountDAO = new AccountDAO();
    private int customerId;

    public void setCustomerId(int id) {
        this.customerId = id;
    }

    @FXML
    private void exportCSV() {
        try {
            String accountNumber = accountIdField.getText().trim();
            if (accountNumber.isEmpty()) {
                reportArea.setText("Please enter an account number!");
                return;
            }

            int accountId = accountDAO.getAccountIdByNumber(accountNumber);
            if (accountId == -1) {
                reportArea.setText("Account number " + accountNumber + " not found!");
                return;
            }

            List<Transaction> transactions = transactionDAO.getTransactionsByAccount(accountId);

            if (transactions.isEmpty()) {
                reportArea.setText("No transactions found for account " + accountNumber);
                return;
            }


            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save CSV Report");
            fileChooser.setInitialFileName("account_" + accountNumber + "_transactions.csv");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("CSV Files", "*.csv")
            );

            File file = fileChooser.showSaveDialog(null);
            if (file != null) {

                CSVExporter.exportToCSV(transactions, file.getAbsolutePath(), accountNumber);

                long successCount = transactions.stream().filter(t -> t.getStatus().startsWith("SUCCESS")).count();
                long failedCount = transactions.size() - successCount;
                double totalAmount = transactions.stream()
                        .filter(t -> t.getStatus().startsWith("SUCCESS"))
                        .mapToDouble(t -> t.getAmount().doubleValue())
                        .sum();

                reportArea.setText("CSV EXPORT COMPLETE!\n\n"
                        + "Account Number: " + accountNumber + "\n"
                        + "File saved: " + file.getName() + "\n"
                        + "Location: " + file.getParent() + "\n\n"
                        + "SUMMARY:\n"
                        + "Total Transactions: " + transactions.size() + "\n"
                        + "Successful: " + successCount + "\n"
                        + "Failed: " + failedCount + "\n"
                        + "Total Amount: $" + String.format("%.2f", totalAmount) + "\n\n"
                        + "Open the CSV file to see full transaction details.");
            }

        } catch (Exception e) {
            reportArea.setText("Error exporting CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void dailySummary() {
        try {
            LocalDate date = datePicker.getValue();
            if (date == null) {
                reportArea.setText("Please select a date!");
                return;
            }
            String summary = reportService.getDailySummary(date);

            String accountNumber = accountIdField.getText().trim();
            if (!accountNumber.isEmpty()) {
                int accountId = accountDAO.getAccountIdByNumber(accountNumber);
                if (accountId != -1) {
                    List<Transaction> accountTxns = transactionDAO.getTransactionsByAccount(accountId);
                    long accountSuccess = accountTxns.stream()
                            .filter(t -> t.getStatus().startsWith("SUCCESS") &&
                                    t.getCreatedAt().toLocalDate().equals(date))
                            .count();
                    summary += "\n\nYour Account " + accountNumber + " had " + accountSuccess + " successful transactions on " + date;
                }
            }

            reportArea.setText(summary);
        } catch (Exception e) {
            reportArea.setText(" Error: " + e.getMessage());
        }
    }

    @FXML
    private void backToDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        DashboardController controller = loader.getController();
        controller.setCustomerId(customerId);
        Stage stage = (Stage) reportArea.getScene().getWindow();
        stage.setScene(scene);
    }
}