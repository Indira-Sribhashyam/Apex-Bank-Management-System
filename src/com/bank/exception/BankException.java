package com.bank.exception;

/**
 * Base exception for all business and operational errors in the Bank Management System.
 * Inherits from RuntimeException (Unchecked Exception) in line with modern Java best practices.
 */
public class BankException extends RuntimeException {
    public BankException(String message) {
        super(message);
    }

    public BankException(String message, Throwable cause) {
        super(message, cause);
    }
}
