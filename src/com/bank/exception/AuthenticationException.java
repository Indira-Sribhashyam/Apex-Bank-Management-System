package com.bank.exception;

/**
 * Thrown when user authentication, registration, or session authorization fails.
 */
public class AuthenticationException extends BankException {
    public AuthenticationException(String message) {
        super(message);
    }
}
