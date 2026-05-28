package com.igirepay.lab3.ui;

import com.igirepay.lab1.Account;
import com.igirepay.lab1.Customer;
import com.igirepay.lab1.Transaction;
import com.igirepay.lab1.WalletAccount;
import com.igirepay.lab1.SavingsAccount;
import com.igirepay.lab2.AccountDAO;
import com.igirepay.lab2.CustomerDAO;
import com.igirepay.lab2.TransactionDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DashboardController {
    @FXML private Label welcomeLabel;
    @FXML private Label totalBalanceLabel, walletBalanceLabel, savingsBalanceLabel;

    @FXML private TableView<Transaction> recentTable;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colTransactionType;
    @FXML private TableColumn<Transaction, BigDecimal> colAmount;
    @FXML private TableColumn<Transaction, String> colStatus;

    private int customerId;
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public void setCustomerId(int id) throws Exception {
        this.customerId = id;
        Customer customer = customerDAO.getCustomerById(id);
        welcomeLabel.setText("Welcome, " + customer.getFullName() + "!");
        loadBalances();
        loadRecentTransactions();
    }

    private void loadBalances() throws SQLException {
        List<Account> accounts = accountDAO.getAccountsByCustomer(customerId);
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal wallet = BigDecimal.ZERO;
        BigDecimal savings = BigDecimal.ZERO;
        for (Account acc : accounts) {
            total = total.add(acc.getBalance());
            if (acc instanceof WalletAccount) wallet = acc.getBalance();
            if (acc instanceof SavingsAccount) savings = acc.getBalance();
        }
        totalBalanceLabel.setText(String.format("$%.2f", total));
        walletBalanceLabel.setText(String.format("$%.2f", wallet));
        savingsBalanceLabel.setText(String.format("$%.2f", savings));
    }

    private void loadRecentTransactions() throws SQLException {
        List<Account> accounts = accountDAO.getAccountsByCustomer(customerId);
        if (!accounts.isEmpty()) {
            int firstAccountId = accounts.get(0).getId();

            List<Transaction> allTransactions = transactionDAO.getTransactionsByAccount(firstAccountId);


            List<Transaction> recent;
            if (allTransactions.size() > 10) {
                recent = new ArrayList<>(allTransactions.subList(0, 10));
            } else {
                recent = new ArrayList<>(allTransactions);
            }

            colDate.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
            colTransactionType.setCellValueFactory(new PropertyValueFactory<>("transactionType"));
            colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
            colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));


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

            recentTable.getItems().setAll(recent);
        }
    }

    @FXML private void manageAccounts() throws Exception { loadScene("accounts.fxml"); }
    @FXML private void transactions() throws Exception { loadScene("transactions.fxml"); }
    @FXML private void history() throws Exception { loadScene("history.fxml"); }
    @FXML private void reports() throws Exception { loadScene("reports.fxml"); }
    @FXML private void changePin() throws Exception { loadScene("changepin.fxml"); }
    @FXML private void logout() throws Exception { loadScene("login.fxml"); }

    private void loadScene(String fxml) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/" + fxml));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());
        Object controller = loader.getController();
        if (controller instanceof AccountsController) ((AccountsController) controller).setCustomerId(customerId);
        if (controller instanceof TransactionsController) ((TransactionsController) controller).setCustomerId(customerId);
        if (controller instanceof HistoryController) ((HistoryController) controller).setCustomerId(customerId);
        if (controller instanceof ReportsController) ((ReportsController) controller).setCustomerId(customerId);
        if (controller instanceof ChangePinController) ((ChangePinController) controller).setCustomerId(customerId);
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        stage.setScene(scene);
    }
}