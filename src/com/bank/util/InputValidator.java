package com.bank.util;

import java.util.regex.Pattern;

/**
 * Utility class for validating user and transaction inputs.
 * Employs Regex patterns for strong validations.
 */
public class InputValidator {

    // Username: Alphanumeric, between 3 and 20 characters
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    
    // Password: At least 6 characters, at least 1 digit, and 1 special character
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[0-9])(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\",./<>?]).{6,}$");
    
    // Account Number: Starting with ACC followed by 5 digits
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^ACC\\d{5}$");

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    public static boolean isValidAccountNumber(String accountNumber) {
        return accountNumber != null && ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches();
    }

    public static boolean isValidAmount(double amount) {
        return amount > 0.0001; // prevent 0, negative, and micro-floating point anomalies
    }
}
