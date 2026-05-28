package com.igirepay.lab1;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int accountId;
    private String referenceId;
    private String transactionType;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;

    public Transaction(int id, int accountId, String referenceId, String transactionType, BigDecimal amount, String status, LocalDateTime createdAt) {
        this.id = id;
        this.accountId = accountId;
        this.referenceId = referenceId;
        this.transactionType = transactionType;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {

        return id;
    }

    public void setId(int id) {

        this.id = id;
    }

    public int getAccountId() {

        return accountId;
    }

    public void setAccountId(int accountId) {

        this.accountId = accountId;
    }

    public String getReferenceId() {

        return referenceId;
    }

    public void setReferenceId(String referenceId) {

        this.referenceId = referenceId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    @Override
    public String toString() {
        return String.format("Transaction{ref=%s, type=%s, amount=%s, status=%s, time=%s}",
                referenceId, transactionType, amount, status, createdAt);
    }
}