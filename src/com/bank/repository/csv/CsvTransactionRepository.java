package com.bank.repository.csv;

import com.bank.model.Transaction;
import com.bank.model.TransactionType;
import com.bank.repository.TransactionRepository;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CSV-based implementation of TransactionRepository.
 * Writes new transaction logs to data/transactions.csv (Append-only mode).
 */
public class CsvTransactionRepository implements TransactionRepository {
    private final Path filePath = Paths.get("data", "transactions.csv");
    private final List<Transaction> transactionList = new ArrayList<>();

    public CsvTransactionRepository() {
        try {
            initFile();
            loadAllTransactions();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize transaction database.", e);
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
                writer.write("transactionId,sourceAccountNumber,destinationAccountNumber,amount,transactionType,timestamp");
                writer.newLine();
            }
        }
    }

    private void loadAllTransactions() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Transaction transaction = parseCsvLine(line);
                transactionList.add(transaction);
            }
        }
    }

    private Transaction parseCsvLine(String line) {
        String[] parts = line.split(",");
        String transactionId = parts[0];
        String sourceAccountNumber = parts[1];
        String destinationAccountNumber = "null".equals(parts[2]) ? null : parts[2];
        double amount = Double.parseDouble(parts[3]);
        TransactionType transactionType = TransactionType.valueOf(parts[4]);
        LocalDateTime timestamp = LocalDateTime.parse(parts[5]);
        return new Transaction(transactionId, sourceAccountNumber, destinationAccountNumber, amount, transactionType, timestamp);
    }

    @Override
    public synchronized void save(Transaction transaction) {
        transactionList.add(transaction);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            writer.write(toCsvLine(transaction));
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to append transaction to CSV.", e);
        }
    }

    private String toCsvLine(Transaction transaction) {
        return String.join(",",
                transaction.getTransactionId(),
                transaction.getSourceAccountNumber(),
                transaction.getDestinationAccountNumber() == null ? "null" : transaction.getDestinationAccountNumber(),
                String.valueOf(transaction.getAmount()),
                transaction.getTransactionType().name(),
                transaction.getTimestamp().toString()
        );
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        if (accountNumber == null) return Collections.emptyList();
        String upperAcc = accountNumber.toUpperCase();
        return transactionList.stream()
                .filter(txn -> upperAcc.equals(txn.getSourceAccountNumber()) || 
                               upperAcc.equals(txn.getDestinationAccountNumber()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Transaction> findAll() {
        return new ArrayList<>(transactionList);
    }
}
