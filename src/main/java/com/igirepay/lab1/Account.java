package com.igirepay.lab1;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public abstract class Account {
    protected int id;
    protected int customerId;
    protected BigDecimal balance;
    protected LocalDateTime createdAt;
    protected boolean isActive;
    protected String accountNumber;

    public Account(int id, int customerId, BigDecimal balance, LocalDateTime createdAt, boolean isActive, String accountNumber) {
        this.id = id;
        this.customerId = customerId;
        this.balance = balance;
        this.createdAt = createdAt;
        this.isActive = isActive;
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getId() {

        return id;
    }

    public void setId(int id) {

        this.id = id;
    }

    public int getCustomerId() {

        return customerId;
    }

    public void setCustomerId(int customerId) {

        this.customerId = customerId;
    }

    public BigDecimal getBalance() {

        return balance;
    }

    public void setBalance(BigDecimal balance) {

        this.balance = balance;
    }

    public LocalDateTime getCreatedAt() {

        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {

        this.createdAt = createdAt;
    }

    public boolean isActive() {

        return isActive;
    }

    public void setActive(boolean active) {

        isActive = active;
    }


    public abstract void withdraw(BigDecimal amount) throws Exception;

    public abstract void deposit(BigDecimal amount);

    public abstract void processTransaction(BigDecimal amount, String type) throws Exception;


    @Override
    public String toString() {
        return String.format("%s{id=%d, balance=%s, active=%s}",
                getClass().getSimpleName(), id, balance, isActive);
    }


}