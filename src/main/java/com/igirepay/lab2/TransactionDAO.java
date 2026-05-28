package com.igirepay.lab2;


import com.igirepay.lab1.Transaction;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void saveTransaction(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, reference_id, transaction_type, amount, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transaction.getAccountId());
            pstmt.setString(2, transaction.getReferenceId());
            pstmt.setString(3, transaction.getTransactionType());
            pstmt.setBigDecimal(4, transaction.getAmount());
            pstmt.setString(5, transaction.getStatus());
            pstmt.executeUpdate();
        }
    }


    public List<Transaction> getTransactionsByAccount(int accountId) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"), rs.getInt("account_id"),
                        rs.getString("reference_id"), rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"), rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
        return list;
    }

    public List<Transaction> getDailyTransactions(LocalDate date) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE DATE(created_at) = ? ORDER BY created_at";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(date));
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Transaction(
                        rs.getInt("id"), rs.getInt("account_id"),
                        rs.getString("reference_id"), rs.getString("transaction_type"),
                        rs.getBigDecimal("amount"), rs.getString("status"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
        return list;
    }
}