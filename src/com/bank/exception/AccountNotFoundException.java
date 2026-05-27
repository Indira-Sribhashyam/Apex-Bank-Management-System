package com.bank.exception;

/**
 * Thrown when an account lookup by account number fails to yield results.
 */
public class AccountNotFoundException extends BankException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
