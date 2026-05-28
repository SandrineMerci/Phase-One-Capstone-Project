package com.igirepay.lab1;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WalletAccount extends Account {


    public WalletAccount(int id, int customerId, BigDecimal balance, LocalDateTime createdAt, boolean isActive, String accountNumber) {
        super(id, customerId, balance, createdAt, isActive, accountNumber);
    }

    public WalletAccount(int id, int customerId, BigDecimal balance, LocalDateTime createdAt, boolean isActive) {
        this(id, customerId, balance, createdAt, isActive, null);
    }

    @Override
    public void withdraw(BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("Amount must be positive");
        }
        if (balance.compareTo(amount) < 0) {
            throw new Exception("Insufficient balance in wallet");
        }
        balance = balance.subtract(amount);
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
        else throw new Exception("Invalid transaction type for wallet");
    }
}