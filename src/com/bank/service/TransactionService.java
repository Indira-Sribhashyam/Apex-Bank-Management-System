package com.bank.service;

import com.bank.model.Transaction;
import com.bank.repository.TransactionRepository;

import java.util.List;

/**
 * Service layer managing transaction logs and history retrieval.
 */
public class TransactionService {
    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Retrieves the complete transaction history for a specific bank account.
     */
    public List<Transaction> getTransactionHistory(String accountNumber) {
        return transactionRepository.findByAccountNumber(accountNumber);
    }

    /**
     * Retrieves all transactions in the system (Admin auditing).
     */
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }
}
