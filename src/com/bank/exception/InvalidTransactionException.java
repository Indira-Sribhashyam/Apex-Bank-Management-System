package com.bank.exception;

/**
 * Thrown when transaction operations violate business rules (e.g. negative amounts, self-transfers).
 */
public class InvalidTransactionException extends BankException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}
