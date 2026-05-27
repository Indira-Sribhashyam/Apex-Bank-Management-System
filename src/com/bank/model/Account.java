package com.bank.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a Bank Account.
 */
public class Account {
    private String accountNumber;
    private long userId;
    private double balance;
    private AccountType accountType;
    private LocalDateTime createdAt;

    // Full constructor
    public Account(String accountNumber, long userId, double balance, AccountType accountType, LocalDateTime createdAt) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.balance = balance;
        this.accountType = accountType;
        this.createdAt = createdAt;
    }

    // New account constructor
    public Account(String accountNumber, long userId, AccountType accountType) {
        this(accountNumber, userId, 0.0, accountType, LocalDateTime.now());
    }

    // Getters and Setters
    public String getAccountNumber() {
        return accountNumber;
    }

    public long getUserId() {
        return userId;
    }

    public double getBalance() {
        return balance;
    }

    // Defensive setter - balance cannot be negative
    public void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.balance = balance;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return "Account{" +
                "accountNumber='" + accountNumber + '\'' +
                ", userId=" + userId +
                ", balance=" + balance +
                ", accountType=" + accountType +
                ", createdAt=" + createdAt +
                '}';
    }
}
