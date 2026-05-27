package com.bank.util;

import com.bank.exception.AuthenticationException;
import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.*;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.repository.csv.CsvAccountRepository;
import com.bank.repository.csv.CsvTransactionRepository;
import com.bank.repository.csv.CsvUserRepository;
import com.bank.service.AccountService;
import com.bank.service.UserService;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Automated test driver class.
 * Validates core business logic, exception handling, and transaction constraints.
 */
public class TestDriver {

    public static void main(String[] args) {
        Logger.info("=== Starting Automated Bank System Tests ===");
        
        // Clean test environment if pre-existing test data exists
        cleanTestData();

        try {
            UserRepository userRepo = new CsvUserRepository();
            AccountRepository accountRepo = new CsvAccountRepository();
            TransactionRepository txnRepo = new CsvTransactionRepository();

            UserService userService = new UserService(userRepo);
            AccountService accountService = new AccountService(accountRepo, txnRepo);

            // 1. Test Registration and Login
            Logger.info("Test 1: User Registration...");
            User user = userService.registerUser("tester", "Test@123", Role.USER);
            assert user.getUsername().equals("tester") : "Username mismatch";
            
            Logger.info("Test 2: Double Registration Validation...");
            try {
                userService.registerUser("tester", "Test@123", Role.USER);
                throw new AssertionError("Allowed duplicate username registration!");
            } catch (AuthenticationException e) {
                Logger.info("-> Passed: Prevented duplicate registration. Error: " + e.getMessage());
            }

            Logger.info("Test 3: Password Strength Validation...");
            try {
                userService.registerUser("weak", "123", Role.USER);
                throw new AssertionError("Allowed weak password registration!");
            } catch (AuthenticationException e) {
                Logger.info("-> Passed: Prevented weak password. Error: " + e.getMessage());
            }

            // 2. Account Initialization
            Logger.info("Test 4: Account Creation & Balances...");
            Account savings = accountService.createAccount(user.getUserId(), AccountType.SAVINGS);
            assert savings.getBalance() == 0.0 : "Initial balance should be 0.0";
            Logger.info("-> Passed: Account created. Number: " + savings.getAccountNumber());

            // 3. Transactions & Constraints
            Logger.info("Test 5: Positive Deposits...");
            accountService.deposit(savings.getAccountNumber(), 1000.0);
            assert accountRepo.findByAccountNumber(savings.getAccountNumber()).getBalance() == 1000.0 : "Deposit balance error";
            Logger.info("-> Passed: Deposited ₹1,000.00 successfully.");

            Logger.info("Test 6: Negative/Invalid Deposit Validation...");
            try {
                accountService.deposit(savings.getAccountNumber(), -50.0);
                throw new AssertionError("Allowed negative deposit!");
            } catch (InvalidTransactionException e) {
                Logger.info("-> Passed: Blocked negative deposit. Error: " + e.getMessage());
            }

            Logger.info("Test 7: Insufficient Funds Withdrawal...");
            try {
                accountService.withdraw(savings.getAccountNumber(), 1500.0);
                throw new AssertionError("Allowed withdrawal exceeding balance!");
            } catch (InsufficientFundsException e) {
                Logger.info("-> Passed: Blocked overdraft. Error: " + e.getMessage());
            }

            Logger.info("Test 8: Successful Withdrawal...");
            accountService.withdraw(savings.getAccountNumber(), 400.0);
            assert accountRepo.findByAccountNumber(savings.getAccountNumber()).getBalance() == 600.0 : "Withdraw balance error";
            Logger.info("-> Passed: Withdrew ₹400.00. Balance is ₹600.00");

            // 4. Funds Transfer Validation
            Logger.info("Test 9: Transfer Operations...");
            User recipientUser = userService.registerUser("recipient", "Recip@123", Role.USER);
            Account recipientAccount = accountService.createAccount(recipientUser.getUserId(), AccountType.SAVINGS);
            
            accountService.transfer(savings.getAccountNumber(), recipientAccount.getAccountNumber(), 250.0);
            assert accountRepo.findByAccountNumber(savings.getAccountNumber()).getBalance() == 350.0 : "Sender balance transfer error";
            assert accountRepo.findByAccountNumber(recipientAccount.getAccountNumber()).getBalance() == 250.0 : "Recipient balance transfer error";
            Logger.info("-> Passed: Transferred ₹250.00 from tester to recipient.");

            Logger.info("Test 10: Self-Transfer Validation...");
            try {
                accountService.transfer(savings.getAccountNumber(), savings.getAccountNumber(), 100.0);
                throw new AssertionError("Allowed self-transfer!");
            } catch (InvalidTransactionException e) {
                Logger.info("-> Passed: Blocked self-transfer. Error: " + e.getMessage());
            }

            Logger.info("\n*** ALL INTEGRATION TESTS PASSED SUCCESSFULLY! SYSTEM RUNTIME INTEGRITY SECURED. ***\n");

        } catch (Exception e) {
            Logger.error("TEST SUITE RUNTIME CRASHED:");
            e.printStackTrace();
            System.exit(1);
        } finally {
            // Cleanup database folder after test completes
            cleanTestData();
        }
    }

    private static void cleanTestData() {
        try {
            Files.deleteIfExists(Paths.get("data", "users.csv"));
            Files.deleteIfExists(Paths.get("data", "accounts.csv"));
            Files.deleteIfExists(Paths.get("data", "transactions.csv"));
            Files.deleteIfExists(Paths.get("data"));
        } catch (IOException ignored) {}
    }
}
