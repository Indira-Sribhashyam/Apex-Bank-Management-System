package com.bank.repository;

import com.bank.model.Transaction;
import java.util.List;

/**
 * Interface defining data access operations for Transactions.
 */
public interface TransactionRepository {
    void save(Transaction transaction);
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findAll();
}
