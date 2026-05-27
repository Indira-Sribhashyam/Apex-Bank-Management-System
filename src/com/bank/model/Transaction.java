package com.bank.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a financial transaction log.
 */
public class Transaction {
    private String transactionId;
    private String sourceAccountNumber;
    private String destinationAccountNumber; // can be null for Deposit/Withdrawal
    private double amount;
    private TransactionType transactionType;
    private LocalDateTime timestamp;

    // Full constructor
    public Transaction(String transactionId, String sourceAccountNumber, String destinationAccountNumber,
                       double amount, TransactionType transactionType, LocalDateTime timestamp) {
        this.transactionId = transactionId;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
        this.amount = amount;
        this.transactionType = transactionType;
        this.timestamp = timestamp;
    }

    // New transaction constructor
    public Transaction(String transactionId, String sourceAccountNumber, String destinationAccountNumber,
                       double amount, TransactionType transactionType) {
        this(transactionId, sourceAccountNumber, destinationAccountNumber, amount, transactionType, LocalDateTime.now());
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getSourceAccountNumber() {
        return sourceAccountNumber;
    }

    public String getDestinationAccountNumber() {
        return destinationAccountNumber;
    }

    public double getAmount() {
        return amount;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", sourceAccountNumber='" + sourceAccountNumber + '\'' +
                ", destinationAccountNumber='" + destinationAccountNumber + '\'' +
                ", amount=" + amount +
                ", transactionType=" + transactionType +
                ", timestamp=" + timestamp +
                '}';
    }
}
