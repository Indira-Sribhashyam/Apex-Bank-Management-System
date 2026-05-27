package com.bank;

import com.bank.exception.BankException;
import com.bank.model.*;
import com.bank.repository.AccountRepository;
import com.bank.repository.TransactionRepository;
import com.bank.repository.UserRepository;
import com.bank.repository.csv.CsvAccountRepository;
import com.bank.repository.csv.CsvTransactionRepository;
import com.bank.repository.csv.CsvUserRepository;
import com.bank.service.AccountService;
import com.bank.service.UserService;
import com.bank.service.TransactionService;
import com.bank.util.Logger;

import java.util.List;
import java.util.Scanner;

/**
 * Main application entry point for the Bank Management System CLI.
 * Orchestrates layers, handles session routing, and processes input.
 */
public class Main {
    // Services
    private static UserService userService;
    private static AccountService accountService;
    private static TransactionService transactionService;

    // Session State
    private static User currentUser = null;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        Logger.info("Starting Bank Management System...");
        
        try {
            // Instantiate Repository Implementations (CSV-based)
            UserRepository userRepository = new CsvUserRepository();
            AccountRepository accountRepository = new CsvAccountRepository();
            TransactionRepository transactionRepository = new CsvTransactionRepository();

            // Instantiate Services
            userService = new UserService(userRepository);
            accountService = new AccountService(accountRepository, transactionRepository);
            transactionService = new TransactionService(transactionRepository);

            // Seed initial data if empty to ease interview testing
            seedDefaultData(userRepository);

        } catch (Exception e) {
            Logger.error("Fatal system initialization error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        // Run primary program loop
        runMainLoop();
    }

    /**
     * Seeds initial test credentials if the CSV database is clean/empty.
     */
    private static void seedDefaultData(UserRepository userRepository) {
        if (userRepository.findAll().isEmpty()) {
            Logger.info("No pre-existing users found. Seeding default demo accounts:");
            User seededAdmin = userService.registerUser("admin", "Admin@123", Role.ADMIN);
            User seededUser = userService.registerUser("user1", "User@123", Role.USER);
            
            // Seed a starting account for user1
            Account seededAccount = accountService.createAccount(seededUser.getUserId(), AccountType.SAVINGS);
            accountService.deposit(seededAccount.getAccountNumber(), 5000.0);
            
            Logger.info("Seeded Admin: username='admin', password='Admin@123' [Role: ADMIN]");
            Logger.info("Seeded Customer: username='user1', password='User@123' [Role: USER]");
            Logger.info("Created Account " + seededAccount.getAccountNumber() + " for user1 with ₹5,000.00 initial deposit.");
        }
    }

    private static void runMainLoop() {
        while (true) {
            if (currentUser == null) {
                showPublicMenu();
            } else if (currentUser.getRole() == Role.ADMIN) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    private static void showPublicMenu() {
        System.out.println("\n============ WELCOME TO APEX BANK ============");
        System.out.println("1. Register Account");
        System.out.println("2. Login to Portal");
        System.out.println("3. Exit System");
        System.out.print("Select choice: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> handleRegistration();
            case "2" -> handleLogin();
            case "3" -> {
                Logger.info("Thank you for using Apex Bank. Goodbye!");
                System.exit(0);
            }
            default -> Logger.warn("Invalid selection. Please choose 1, 2, or 3.");
        }
    }

    private static void showCustomerMenu() {
        System.out.printf("\n============ CUSTOMER PORTAL (Logged in: %s) ============\n", currentUser.getUsername());
        System.out.println("1. Create New Bank Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Transfer Funds");
        System.out.println("5. Check Balance & Accounts");
        System.out.println("6. Transaction Statement");
        System.out.println("7. Logout");
        System.out.print("Select choice: ");

        String choice = scanner.nextLine().trim();
        try {
            switch (choice) {
                case "1" -> handleCreateAccount();
                case "2" -> handleDeposit();
                case "3" -> handleWithdraw();
                case "4" -> handleTransfer();
                case "5" -> handleCheckBalance();
                case "6" -> handleTransactionStatement();
                case "7" -> handleLogout();
                default -> Logger.warn("Invalid choice. Please select from 1-7.");
            }
        } catch (BankException e) {
            Logger.warn("Transaction Failed: " + e.getMessage());
        } catch (Exception e) {
            Logger.error("Unexpected failure: " + e.getMessage());
        }
    }

    private static void showAdminMenu() {
        System.out.printf("\n============ ADMINISTRATIVE CONSOLE (Admin: %s) ============\n", currentUser.getUsername());
        System.out.println("1. View System Users");
        System.out.println("2. View All Accounts");
        System.out.println("3. View Central Transaction Logs");
        System.out.println("4. Register New Administrator");
        System.out.println("5. Logout");
        System.out.print("Select choice: ");

        String choice = scanner.nextLine().trim();
        try {
            switch (choice) {
                case "1" -> handleAdminViewUsers();
                case "2" -> handleAdminViewAccounts();
                case "3" -> handleAdminViewTransactions();
                case "4" -> handleAdminRegisterAdmin();
                case "5" -> handleLogout();
                default -> Logger.warn("Invalid choice. Please select from 1-5.");
            }
        } catch (BankException e) {
            Logger.warn("Operation Failed: " + e.getMessage());
        } catch (Exception e) {
            Logger.error("Unexpected error: " + e.getMessage());
        }
    }

    // --- Presentation Logic Handlers ---

    private static void handleRegistration() {
        System.out.println("\n--- Customer Registration ---");
        System.out.print("Enter username (alphanumeric, 3-20 chars): ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter password (min 6 chars, 1 digit, 1 special char): ");
        String password = scanner.nextLine().trim();

        try {
            User registered = userService.registerUser(username, password, Role.USER);
            Logger.info("Registration successful! Account ID generated: " + registered.getUserId());
        } catch (BankException e) {
            Logger.warn("Registration failed: " + e.getMessage());
        }
    }

    private static void handleLogin() {
        System.out.println("\n--- User Portal Login ---");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        try {
            currentUser = userService.login(username, password);
            Logger.info("Welcome back, " + currentUser.getUsername() + "! Session authenticated successfully.");
        } catch (BankException e) {
            Logger.warn("Authentication failed: " + e.getMessage());
        }
    }

    private static void handleCreateAccount() {
        System.out.println("\n--- Create Bank Account ---");
        System.out.println("Select Account Type:");
        System.out.println("1. SAVINGS (Normal standard account)");
        System.out.println("2. CURRENT (Business/overdraft account)");
        System.out.print("Choice (1 or 2): ");
        String typeChoice = scanner.nextLine().trim();
        AccountType type;
        if ("1".equals(typeChoice)) {
            type = AccountType.SAVINGS;
        } else if ("2".equals(typeChoice)) {
            type = AccountType.CURRENT;
        } else {
            Logger.warn("Aborting. Invalid account type selection.");
            return;
        }

        Account newAcc = accountService.createAccount(currentUser.getUserId(), type);
        Logger.info("Account successfully initialized! Account Number: " + newAcc.getAccountNumber());
    }

    private static void handleDeposit() {
        System.out.println("\n--- Deposit Funds ---");
        List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
        if (accounts.isEmpty()) {
            Logger.warn("You do not own any accounts yet. Create an account first.");
            return;
        }
        
        System.out.println("Your Accounts:");
        accounts.forEach(acc -> System.out.printf("- %s (%s) | Balance: ₹%.2f%n", acc.getAccountNumber(), acc.getAccountType(), acc.getBalance()));
        
        System.out.print("Enter account number to deposit into: ");
        String accNo = scanner.nextLine().trim().toUpperCase();
        System.out.print("Enter deposit amount (INR): ");
        double amount = readDoubleInput();

        accountService.deposit(accNo, amount);
        Logger.info("Deposit of ₹" + String.format("%.2f", amount) + " completed. Check balance.");
    }

    private static void handleWithdraw() {
        System.out.println("\n--- Withdraw Funds ---");
        List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
        if (accounts.isEmpty()) {
            Logger.warn("You do not own any accounts yet.");
            return;
        }

        System.out.println("Your Accounts:");
        accounts.forEach(acc -> System.out.printf("- %s (%s) | Balance: ₹%.2f%n", acc.getAccountNumber(), acc.getAccountType(), acc.getBalance()));

        System.out.print("Enter account number to withdraw from: ");
        String accNo = scanner.nextLine().trim().toUpperCase();
        System.out.print("Enter withdrawal amount (INR): ");
        double amount = readDoubleInput();

        accountService.withdraw(accNo, amount);
        Logger.info("Withdrawal of ₹" + String.format("%.2f", amount) + " approved.");
    }

    private static void handleTransfer() {
        System.out.println("\n--- Direct Funds Transfer ---");
        List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
        if (accounts.isEmpty()) {
            Logger.warn("You do not own any accounts to send money from.");
            return;
        }

        System.out.println("Your Accounts:");
        accounts.forEach(acc -> System.out.printf("- %s (%s) | Balance: ₹%.2f%n", acc.getAccountNumber(), acc.getAccountType(), acc.getBalance()));

        System.out.print("Enter source account number: ");
        String srcAcc = scanner.nextLine().trim().toUpperCase();
        System.out.print("Enter recipient account number: ");
        String destAcc = scanner.nextLine().trim().toUpperCase();
        System.out.print("Enter transfer amount (INR): ");
        double amount = readDoubleInput();

        accountService.transfer(srcAcc, destAcc, amount);
        Logger.info("Successfully transferred ₹" + String.format("%.2f", amount) + " from " + srcAcc + " to " + destAcc + ".");
    }

    private static void handleCheckBalance() {
        System.out.println("\n--- Checking Account Balances ---");
        List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
        if (accounts.isEmpty()) {
            Logger.info("You currently have no open bank accounts.");
            return;
        }

        System.out.println("---------------------------------------------------------------");
        System.out.printf("%-15s | %-12s | %-15s | %-20s%n", "Account Number", "Type", "Balance", "Opening Date");
        System.out.println("---------------------------------------------------------------");
        for (Account acc : accounts) {
            System.out.printf("%-15s | %-12s | ₹%-14.2f | %-20s%n",
                    acc.getAccountNumber(),
                    acc.getAccountType().name(),
                    acc.getBalance(),
                    acc.getCreatedAt().toString().substring(0, 19).replace("T", " ")
            );
        }
        System.out.println("---------------------------------------------------------------");
    }

    private static void handleTransactionStatement() {
        System.out.println("\n--- Account Statements ---");
        List<Account> accounts = accountService.getAccountsByUserId(currentUser.getUserId());
        if (accounts.isEmpty()) {
            Logger.warn("No active accounts found.");
            return;
        }

        System.out.print("Select account number to print statements for: ");
        String accNo = scanner.nextLine().trim().toUpperCase();

        // Verify ownership
        boolean owns = accounts.stream().anyMatch(acc -> acc.getAccountNumber().equalsIgnoreCase(accNo));
        if (!owns) {
            Logger.warn("You do not have access authorization for account " + accNo);
            return;
        }

        List<Transaction> transactions = transactionService.getTransactionHistory(accNo);
        if (transactions.isEmpty()) {
            Logger.info("No transaction history recorded for account: " + accNo);
            return;
        }

        System.out.println("\n-----------------------------------------------------------------------------------------");
        System.out.printf("%-12s | %-12s | %-12s | %-10s | %-12s | %-20s%n", 
                "Txn ID", "Source", "Destination", "Amount", "Type", "Timestamp");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Transaction txn : transactions) {
            System.out.printf("%-12s | %-12s | %-12s | ₹%-9.2f | %-12s | %-20s%n",
                    txn.getTransactionId(),
                    txn.getSourceAccountNumber(),
                    txn.getDestinationAccountNumber() == null ? "N/A" : txn.getDestinationAccountNumber(),
                    txn.getAmount(),
                    txn.getTransactionType().name(),
                    txn.getTimestamp().toString().substring(0, 19).replace("T", " ")
            );
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    private static void handleLogout() {
        Logger.info("User '" + currentUser.getUsername() + "' logged out. Session closed.");
        currentUser = null;
    }

    // --- Administrative Actions ---

    private static void handleAdminViewUsers() {
        System.out.println("\n--- Registered Users Database ---");
        List<User> users = userService.getAllUsers();
        System.out.println("-----------------------------------------------------------------------------");
        System.out.printf("%-8s | %-15s | %-10s | %-25s%n", "User ID", "Username", "Role", "Date Created");
        System.out.println("-----------------------------------------------------------------------------");
        for (User u : users) {
            System.out.printf("%-8d | %-15s | %-10s | %-25s%n",
                    u.getUserId(),
                    u.getUsername(),
                    u.getRole().name(),
                    u.getCreatedAt().toString().substring(0, 19).replace("T", " ")
            );
        }
        System.out.println("-----------------------------------------------------------------------------");
    }

    private static void handleAdminViewAccounts() {
        System.out.println("\n--- System Accounts Database ---");
        List<Account> accounts = accountService.getAllAccounts();
        System.out.println("-----------------------------------------------------------------------------------");
        System.out.printf("%-15s | %-10s | %-12s | %-15s | %-20s%n", "Account No", "Owner ID", "Type", "Balance", "Opening Date");
        System.out.println("-----------------------------------------------------------------------------------");
        for (Account acc : accounts) {
            System.out.printf("%-15s | %-10d | %-12s | ₹%-14.2f | %-20s%n",
                    acc.getAccountNumber(),
                    acc.getUserId(),
                    acc.getAccountType().name(),
                    acc.getBalance(),
                    acc.getCreatedAt().toString().substring(0, 19).replace("T", " ")
            );
        }
        System.out.println("-----------------------------------------------------------------------------------");
    }

    private static void handleAdminViewTransactions() {
        System.out.println("\n--- Central Auditing: Transaction Logs ---");
        List<Transaction> transactions = transactionService.getAllTransactions();
        if (transactions.isEmpty()) {
            Logger.info("No system transactions exist.");
            return;
        }

        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-12s | %-12s | %-12s | %-10s | %-12s | %-20s%n", 
                "Txn ID", "Source", "Destination", "Amount", "Type", "Timestamp");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Transaction txn : transactions) {
            System.out.printf("%-12s | %-12s | %-12s | ₹%-9.2f | %-12s | %-20s%n",
                    txn.getTransactionId(),
                    txn.getSourceAccountNumber(),
                    txn.getDestinationAccountNumber() == null ? "N/A" : txn.getDestinationAccountNumber(),
                    txn.getAmount(),
                    txn.getTransactionType().name(),
                    txn.getTimestamp().toString().substring(0, 19).replace("T", " ")
            );
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    private static void handleAdminRegisterAdmin() {
        System.out.println("\n--- Register Admin Account ---");
        System.out.print("Enter administrator username: ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter administrator password: ");
        String password = scanner.nextLine().trim();

        try {
            User registered = userService.registerUser(username, password, Role.ADMIN);
            Logger.info("Admin account successfully created! ID: " + registered.getUserId());
        } catch (BankException e) {
            Logger.warn("Failed to create admin: " + e.getMessage());
        }
    }

    // --- Private Parsing Utilities ---

    private static double readDoubleInput() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid format. Please enter a valid decimal number: ");
            }
        }
    }
}
