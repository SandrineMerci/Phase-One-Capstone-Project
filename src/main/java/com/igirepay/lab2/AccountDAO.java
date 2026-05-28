package com.igirepay.lab2;

import com.igirepay.lab1.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {


    public void createAccount(int customerId, String accountType, BigDecimal initialBalance) throws SQLException {
        String accountNumber = generateUniqueAccountNumber();

        String sql = "INSERT INTO accounts (customer_id, account_type, balance, account_number) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            pstmt.setString(2, accountType);
            pstmt.setBigDecimal(3, initialBalance);
            pstmt.setString(4, accountNumber);
            pstmt.executeUpdate();
            System.out.println("✅ Account created! Account Number: " + accountNumber);
        }
    }


    private String generateUniqueAccountNumber() throws SQLException {
        String accountNumber;
        boolean isUnique = false;

        while (!isUnique) {

            accountNumber = String.valueOf((int)(Math.random() * 90000000) + 10000000);


            String checkSql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(checkSql)) {
                pstmt.setString(1, accountNumber);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next() && rs.getInt(1) == 0) {
                    isUnique = true;
                    return accountNumber;
                }
            }
        }
        return "00000000";
    }


    public Account getAccountById(int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String type = rs.getString("account_type");
                String accountNumber = rs.getString("account_number");
                if ("WALLET".equals(type)) {
                    WalletAccount acc = new WalletAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(accountNumber);
                    return acc;
                } else {
                    SavingsAccount acc = new SavingsAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(accountNumber);
                    return acc;
                }
            }
            return null;
        }
    }

    public Account getAccountByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number = ? AND is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String type = rs.getString("account_type");
                if ("WALLET".equals(type)) {
                    WalletAccount acc = new WalletAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(rs.getString("account_number"));
                    return acc;
                } else {
                    SavingsAccount acc = new SavingsAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(rs.getString("account_number"));
                    return acc;
                }
            }
            return null;
        }
    }

    public int getAccountIdByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT id FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            return -1;
        }
    }

    public List<Account> getAccountsByCustomer(int customerId) throws SQLException {
        List<Account> list = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ? AND is_active = true";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                if ("WALLET".equals(rs.getString("account_type"))) {
                    WalletAccount acc = new WalletAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(rs.getString("account_number"));
                    list.add(acc);
                } else {
                    SavingsAccount acc = new SavingsAccount(
                            rs.getInt("id"), rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"), rs.getTimestamp("created_at").toLocalDateTime(),
                            rs.getBoolean("is_active")
                    );
                    acc.setAccountNumber(rs.getString("account_number"));
                    list.add(acc);
                }
            }
        }
        return list;
    }

    public void updateAccountBalance(int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBigDecimal(1, newBalance);
            pstmt.setInt(2, accountId);
            pstmt.executeUpdate();
        }
    }

    public void deleteAccount(int accountId) throws SQLException {
        String sql = "DELETE FROM accounts WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            pstmt.executeUpdate();
        }
    }


    public void deleteAccountByNumber(String accountNumber) throws SQLException {
        String sql = "DELETE FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.executeUpdate();
        }
    }

    public void deactivateAccount(int accountId) throws SQLException {
        String sql = "UPDATE accounts SET is_active = false WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            pstmt.executeUpdate();
        }
    }

    public void deactivateAccountByNumber(String accountNumber) throws SQLException {
        String sql = "UPDATE accounts SET is_active = false WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            pstmt.executeUpdate();
        }
    }

    public boolean accountExists(String accountNumber) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }

    public BigDecimal getBalanceByNumber(String accountNumber) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getBigDecimal("balance");
            }
            return BigDecimal.ZERO;
        }
    }
}