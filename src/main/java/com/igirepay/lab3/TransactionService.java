package com.igirepay.lab3;

import com.igirepay.lab1.Account;
import com.igirepay.lab1.Transaction;
import com.igirepay.lab2.AccountDAO;
import com.igirepay.lab2.DatabaseConnection;
import com.igirepay.lab2.ProcessedRequestDAO;
import com.igirepay.lab2.TransactionDAO;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;

public class TransactionService {
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ProcessedRequestDAO processedRequestDAO = new ProcessedRequestDAO();

    public String processTransaction(int accountId, BigDecimal amount, String type, String referenceId) throws Exception {

        if (processedRequestDAO.isReferenceProcessed(referenceId)) {

            saveFailedTransaction(accountId, referenceId, type, amount, "DUPLICATE_REQUEST");
            throw new Exception("Duplicate transaction: Reference ID " + referenceId + " already processed.");
        }

        Account account = null;
        try {
            account = accountDAO.getAccountById(accountId);
            if (account == null || !account.isActive()) {
                saveFailedTransaction(accountId, referenceId, type, amount, "ACCOUNT_NOT_FOUND");
                throw new Exception("Account not found or inactive");
            }

            account.processTransaction(amount, type);
            accountDAO.updateAccountBalance(accountId, account.getBalance());

            Transaction tx = new Transaction(0, accountId, referenceId, type, amount, "SUCCESS", LocalDateTime.now());
            transactionDAO.saveTransaction(tx);
            processedRequestDAO.saveProcessedRequest(referenceId);
            return referenceId;

        } catch (Exception e) {
            String errorType = getErrorType(e.getMessage(), type);
            saveFailedTransaction(accountId, referenceId, type, amount, errorType);
            throw e;
        }
    }

    public String processTransactionByAccountNumber(String accountNumber, BigDecimal amount, String type, String referenceId) throws Exception {
        if (processedRequestDAO.isReferenceProcessed(referenceId)) {
            saveFailedTransactionByNumber(accountNumber, referenceId, type, amount, "DUPLICATE_REQUEST");
            throw new Exception("Duplicate transaction: Reference ID " + referenceId + " already processed.");
        }

        int accountId = accountDAO.getAccountIdByNumber(accountNumber);
        if (accountId == -1) {
            saveFailedTransactionByNumber(accountNumber, referenceId, type, amount, "ACCOUNT_NOT_FOUND");
            throw new Exception("Account number " + accountNumber + " not found");
        }

        return processTransaction(accountId, amount, type, referenceId);
    }

    public void transfer(int fromAccountId, int toAccountId, BigDecimal amount, String referenceId) throws Exception {
        if (processedRequestDAO.isReferenceProcessed(referenceId)) {
            saveFailedTransaction(fromAccountId, referenceId, "TRANSFER", amount, "DUPLICATE_REQUEST");
            throw new Exception("Duplicate transfer request");
        }

        Connection conn = null;
        try {
            Account from = accountDAO.getAccountById(fromAccountId);
            Account to = accountDAO.getAccountById(toAccountId);

            if (from == null || to == null) {
                saveFailedTransaction(fromAccountId, referenceId, "TRANSFER", amount, "ACCOUNT_NOT_FOUND");
                throw new Exception("Account not found");
            }

            if (!from.isActive() || !to.isActive()) {
                saveFailedTransaction(fromAccountId, referenceId, "TRANSFER", amount, "INACTIVE_ACCOUNT");
                throw new Exception("Inactive account(s)");
            }

            from.withdraw(amount);
            to.deposit(amount);

            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            accountDAO.updateAccountBalance(fromAccountId, from.getBalance());
            accountDAO.updateAccountBalance(toAccountId, to.getBalance());

            Transaction debit = new Transaction(0, fromAccountId, referenceId + "_DEBIT", "TRANSFER", amount, "SUCCESS", LocalDateTime.now());
            Transaction credit = new Transaction(0, toAccountId, referenceId + "_CREDIT", "TRANSFER", amount, "SUCCESS", LocalDateTime.now());

            transactionDAO.saveTransaction(debit);
            transactionDAO.saveTransaction(credit);
            processedRequestDAO.saveProcessedRequest(referenceId);
            conn.commit();

        } catch (Exception e) {
            if (conn != null) conn.rollback();
            saveFailedTransaction(fromAccountId, referenceId, "TRANSFER", amount, getErrorType(e.getMessage(), "TRANSFER"));
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void transferByAccountNumber(String fromAccountNumber, String toAccountNumber, BigDecimal amount, String referenceId) throws Exception {
        if (processedRequestDAO.isReferenceProcessed(referenceId)) {
            saveFailedTransactionByNumber(fromAccountNumber, referenceId, "TRANSFER", amount, "DUPLICATE_REQUEST");
            throw new Exception("Duplicate transfer request");
        }

        int fromAccountId = accountDAO.getAccountIdByNumber(fromAccountNumber);
        int toAccountId = accountDAO.getAccountIdByNumber(toAccountNumber);

        if (fromAccountId == -1) {
            saveFailedTransactionByNumber(fromAccountNumber, referenceId, "TRANSFER", amount, "FROM_ACCOUNT_NOT_FOUND");
            throw new Exception("From account number " + fromAccountNumber + " not found");
        }
        if (toAccountId == -1) {
            saveFailedTransactionByNumber(toAccountNumber, referenceId, "TRANSFER", amount, "TO_ACCOUNT_NOT_FOUND");
            throw new Exception("To account number " + toAccountNumber + " not found");
        }

        transfer(fromAccountId, toAccountId, amount, referenceId);
    }

    private void saveFailedTransaction(int accountId, String referenceId, String type, BigDecimal amount, String failureReason) {
        try {
            String status = "FAILED: " + failureReason;
            Transaction failedTx = new Transaction(0, accountId, referenceId, type, amount, status, LocalDateTime.now());
            transactionDAO.saveTransaction(failedTx);
            System.out.println("⚠️ Failed transaction recorded: " + failureReason);
        } catch (Exception e) {
            System.err.println("Could not save failed transaction: " + e.getMessage());
        }
    }

    private void saveFailedTransactionByNumber(String accountNumber, String referenceId, String type, BigDecimal amount, String failureReason) {
        try {
            int accountId = accountDAO.getAccountIdByNumber(accountNumber);
            if (accountId != -1) {
                saveFailedTransaction(accountId, referenceId, type, amount, failureReason);
            } else {

                String status = "FAILED: " + failureReason + " (Account: " + accountNumber + ")";
                Transaction failedTx = new Transaction(0, 0, referenceId, type, amount, status, LocalDateTime.now());
                transactionDAO.saveTransaction(failedTx);
            }
        } catch (Exception e) {
            System.err.println("Could not save failed transaction: " + e.getMessage());
        }
    }

    private String getErrorType(String errorMessage, String transactionType) {
        errorMessage = errorMessage.toLowerCase();
        if (errorMessage.contains("balance")) return "INSUFFICIENT_BALANCE";
        if (errorMessage.contains("limit")) return "LIMIT_EXCEEDED";
        if (errorMessage.contains("positive")) return "INVALID_AMOUNT";
        if (errorMessage.contains("inactive")) return "INACTIVE_ACCOUNT";
        if (errorMessage.contains("not found")) return "ACCOUNT_NOT_FOUND";
        return "UNKNOWN_ERROR";
    }
}