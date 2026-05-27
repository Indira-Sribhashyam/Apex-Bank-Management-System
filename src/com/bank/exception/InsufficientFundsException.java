package com.bank.exception;

/**
 * Thrown when a withdrawal or fund transfer exceeds the available account balance.
 */
public class InsufficientFundsException extends BankException {
    public InsufficientFundsException(String message) {
        super(message);
    }
}
