package com.igirepay.lab3;

import com.igirepay.lab1.Transaction;
import com.igirepay.lab2.AccountDAO;
import com.igirepay.lab2.TransactionDAO;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    public void exportAccountHistory(int accountId, String filepath) throws SQLException, IOException {
        List<Transaction> txns = transactionDAO.getTransactionsByAccount(accountId);

        String accountNumber = accountDAO.getAccountById(accountId).getAccountNumber();
        CSVExporter.exportToCSV(txns, filepath, accountNumber);
    }

    public void exportAccountHistoryByNumber(String accountNumber, String filepath) throws SQLException, IOException {
        int accountId = accountDAO.getAccountIdByNumber(accountNumber);
        if (accountId == -1) {
            throw new SQLException("Account number " + accountNumber + " not found");
        }
        List<Transaction> txns = transactionDAO.getTransactionsByAccount(accountId);
        CSVExporter.exportToCSV(txns, filepath, accountNumber);
    }

    public String getDailySummary(LocalDate date) throws SQLException {
        List<Transaction> txns = transactionDAO.getDailyTransactions(date);
        BigDecimal total = txns.stream()
                .filter(t -> t.getStatus().startsWith("SUCCESS"))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return "Daily Summary for " + date + ": " + txns.size() + " transactions, total successful amount: " + total;
    }
}