package com.bank.repository.csv;

import com.bank.model.Account;
import com.bank.model.AccountType;
import com.bank.repository.AccountRepository;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CSV-based implementation of AccountRepository.
 * Handles loading, updating, and saving account data to data/accounts.csv.
 */
public class CsvAccountRepository implements AccountRepository {
    private final Path filePath = Paths.get("data", "accounts.csv");
    private final Map<String, Account> accountMap = new HashMap<>();

    public CsvAccountRepository() {
        try {
            initFile();
            loadAllAccounts();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize account database.", e);
        }
    }

    private void initFile() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && Files.notExists(parent)) {
            Files.createDirectories(parent);
        }
        if (Files.notExists(filePath)) {
            Files.createFile(filePath);
            // Write CSV Header
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                writer.write("accountNumber,userId,balance,accountType,createdAt");
                writer.newLine();
            }
        }
    }

    private void loadAllAccounts() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Account account = parseCsvLine(line);
                accountMap.put(account.getAccountNumber(), account);
            }
        }
    }

    private Account parseCsvLine(String line) {
        String[] parts = line.split(",");
        String accountNumber = parts[0];
        long userId = Long.parseLong(parts[1]);
        double balance = Double.parseDouble(parts[2]);
        AccountType accountType = AccountType.valueOf(parts[3]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[4]);
        return new Account(accountNumber, userId, balance, accountType, createdAt);
    }

    @Override
    public synchronized void save(Account account) {
        if (accountMap.containsKey(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists.");
        }
        accountMap.put(account.getAccountNumber(), account);
        saveAll(); // Persist changes
    }

    @Override
    public synchronized void update(Account account) {
        if (!accountMap.containsKey(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account does not exist for update.");
        }
        accountMap.put(account.getAccountNumber(), account);
        saveAll(); // Rewrite file to update details (like balance)
    }

    private void saveAll() {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write("accountNumber,userId,balance,accountType,createdAt");
            writer.newLine();
            for (Account account : accountMap.values()) {
                writer.write(toCsvLine(account));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to persist accounts list.", e);
        }
    }

    private String toCsvLine(Account account) {
        return String.join(",",
                account.getAccountNumber(),
                String.valueOf(account.getUserId()),
                String.valueOf(account.getBalance()),
                account.getAccountType().name(),
                account.getCreatedAt().toString()
        );
    }

    @Override
    public Account findByAccountNumber(String accountNumber) {
        if (accountNumber == null) return null;
        return accountMap.get(accountNumber.toUpperCase());
    }

    @Override
    public List<Account> findByUserId(long userId) {
        return accountMap.values().stream()
                .filter(acc -> acc.getUserId() == userId)
                .collect(Collectors.toList());
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accountMap.values());
    }
}
