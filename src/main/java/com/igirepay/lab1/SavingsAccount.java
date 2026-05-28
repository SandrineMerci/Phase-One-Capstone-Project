package com.igirepay.lab1;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SavingsAccount extends Account {
    private static final BigDecimal WITHDRAWAL_LIMIT = new BigDecimal("1000.00");
    private static final BigDecimal TRANSACTION_FEE = new BigDecimal("5.00");

    public SavingsAccount(int id, int customerId, BigDecimal balance, LocalDateTime createdAt, boolean isActive, String accountNumber) {
        super(id, customerId, balance, createdAt, isActive, accountNumber);
    }

    public SavingsAccount(int id, int customerId, BigDecimal balance, LocalDateTime createdAt, boolean isActive) {
        this(id, customerId, balance, createdAt, isActive, null);
    }

    @Override
    public void withdraw(BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Amount must be positive");
        }
        if (amount.compareTo(WITHDRAWAL_LIMIT) > 0) {
            throw new Exception("Withdrawal exceeds limit of " + WITHDRAWAL_LIMIT);
        }
        BigDecimal total = amount.add(TRANSACTION_FEE);
        if (balance.compareTo(total) < 0) {
            throw new Exception("Insufficient balance including fee");
        }
        balance = balance.subtract(total);
    }

    @Override
    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            balance = balance.add(amount);
        }
    }

    @Override
    public void processTransaction(BigDecimal amount, String type) throws Exception {
        if ("WITHDRAWAL".equalsIgnoreCase(type)) withdraw(amount);
        else if ("DEPOSIT".equalsIgnoreCase(type)) deposit(amount);
        else throw new Exception("Invalid transaction type for savings");
    }
}