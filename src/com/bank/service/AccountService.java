package com.bank.service;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.util.InputValidator;

import java.util.List;
import java.util.UUID;

/**
 * Service layer managing bank accounts.
 * Implements thread-safe and deadlock-free business logic.
 */
public class AccountService {
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    /**
     * Creates a new bank account for a user.
     * Generates sequential account numbers (e.g. ACC10001, ACC10002...).
     */
    public synchronized Account createAccount(long userId, AccountType accountType) {
        // Generate account number: ACC + sequential ID
        int maxSeq = accountRepository.findAll().stream()
                .map(Account::getAccountNumber)
                .map(accNo -> accNo.substring(3)) // Get numeric part after "ACC"
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(10000); // Start sequence from 10001

        String nextAccNo = "ACC" + (maxSeq + 1);
        Account account = new Account(nextAccNo, userId, accountType);
        accountRepository.save(account);
        return account;
    }

    /**
     * Thread-safe deposit operation.
     */
    public void deposit(String accountNumber, double amount) {
        if (!InputValidator.isValidAmount(amount)) {
            throw new InvalidTransactionException("Deposit amount must be positive.");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account '" + accountNumber + "' not found.");
        }

        // Synchronize on account object to prevent race conditions on concurrent deposits
        synchronized (account) {
            double newBalance = account.getBalance() + amount;
            account.setBalance(newBalance);
            accountRepository.update(account);
        }

        // Log transaction
        String txnId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction transaction = new Transaction(txnId, accountNumber, null, amount, TransactionType.DEPOSIT);
        transactionRepository.save(transaction);
    }

    /**
     * Thread-safe withdrawal operation.
     */
    public void withdraw(String accountNumber, double amount) {
        if (!InputValidator.isValidAmount(amount)) {
            throw new InvalidTransactionException("Withdrawal amount must be positive.");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account '" + accountNumber + "' not found.");
        }

        synchronized (account) {
            if (account.getBalance() < amount) {
                throw new InsufficientFundsException("Insufficient funds. Available: ₹" + account.getBalance());
            }
            double newBalance = account.getBalance() - amount;
            account.setBalance(newBalance);
            accountRepository.update(account);
        }

        // Log transaction
        String txnId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction transaction = new Transaction(txnId, accountNumber, null, amount, TransactionType.WITHDRAW);
        transactionRepository.save(transaction);
    }

    /**
     * Deadlock-free funds transfer operation.
     * Prevents deadlock by locking resources in a consistent, alphabetical order.
     */
    public void transfer(String sourceAccountNumber, String destinationAccountNumber, double amount) {
        if (!InputValidator.isValidAmount(amount)) {
            throw new InvalidTransactionException("Transfer amount must be positive.");
        }
        if (sourceAccountNumber.equalsIgnoreCase(destinationAccountNumber)) {
            throw new InvalidTransactionException("Source and destination account numbers must be different.");
        }

        Account sourceAcc = accountRepository.findByAccountNumber(sourceAccountNumber);
        Account destAcc = accountRepository.findByAccountNumber(destinationAccountNumber);

        if (sourceAcc == null) {
            throw new AccountNotFoundException("Sender account '" + sourceAccountNumber + "' not found.");
        }
        if (destAcc == null) {
            throw new AccountNotFoundException("Recipient account '" + destinationAccountNumber + "' not found.");
        }

        // --- DEADLOCK PREVENTION ---
        // Lock acquisition order based on alphabetical sorting of account numbers
        Account firstLock = sourceAcc.getAccountNumber().compareTo(destAcc.getAccountNumber()) < 0 ? sourceAcc : destAcc;
        Account secondLock = firstLock == sourceAcc ? destAcc : sourceAcc;

        synchronized (firstLock) {
            synchronized (secondLock) {
                if (sourceAcc.getBalance() < amount) {
                    throw new InsufficientFundsException("Insufficient funds. Available: ₹" + sourceAcc.getBalance());
                }

                sourceAcc.setBalance(sourceAcc.getBalance() - amount);
                destAcc.setBalance(destAcc.getBalance() + amount);

                // Update database
                accountRepository.update(sourceAcc);
                accountRepository.update(destAcc);
            }
        }

        // Log transaction
        String txnId = "TXN" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Transaction transaction = new Transaction(txnId, sourceAccountNumber, destinationAccountNumber, amount, TransactionType.TRANSFER);
        transactionRepository.save(transaction);
    }

    /**
     * Checks balance of a specific account.
     */
    public double getBalance(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account '" + accountNumber + "' not found.");
        }
        return account.getBalance();
    }

    /**
     * Retrieves all accounts associated with a specific user.
     */
    public List<Account> getAccountsByUserId(long userId) {
        return accountRepository.findByUserId(userId);
    }

    /**
     * Retrieves all system accounts (Admin feature).
     */
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
}
