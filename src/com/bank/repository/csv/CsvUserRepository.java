package com.bank.repository.csv;

import com.bank.model.Role;
import com.bank.model.User;
import com.bank.repository.UserRepository;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

/**
 * CSV-based implementation of UserRepository.
 * Maintains an in-memory cache for O(1) reads, persisting writes to data/users.csv.
 */
public class CsvUserRepository implements UserRepository {
    private final Path filePath = Paths.get("data", "users.csv");
    private final Map<Long, User> userByIdMap = new HashMap<>();
    private final Map<String, User> userByUsernameMap = new HashMap<>();

    public CsvUserRepository() {
        try {
            initFile();
            loadAllUsers();
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize user database.", e);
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
                writer.write("userId,username,hashedPassword,role,createdAt");
                writer.newLine();
            }
        }
    }

    private void loadAllUsers() throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String header = reader.readLine(); // skip header
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User user = parseCsvLine(line);
                userByIdMap.put(user.getUserId(), user);
                userByUsernameMap.put(user.getUsername().toLowerCase(), user);
            }
        }
    }

    private User parseCsvLine(String line) {
        String[] parts = line.split(",");
        long userId = Long.parseLong(parts[0]);
        String username = parts[1];
        String hashedPassword = parts[2];
        Role role = Role.valueOf(parts[3]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[4]);
        return new User(userId, username, hashedPassword, role, createdAt);
    }

    @Override
    public synchronized void save(User user) {
        if (userByUsernameMap.containsKey(user.getUsername().toLowerCase())) {
            throw new IllegalArgumentException("Username already exists.");
        }
        userByIdMap.put(user.getUserId(), user);
        userByUsernameMap.put(user.getUsername().toLowerCase(), user);
        
        // Append user to CSV file
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardOpenOption.APPEND)) {
            writer.write(toCsvLine(user));
            writer.newLine();
        } catch (IOException e) {
            throw new RuntimeException("Failed to persist user to CSV.", e);
        }
    }

    private String toCsvLine(User user) {
        return String.join(",",
                String.valueOf(user.getUserId()),
                user.getUsername(),
                user.getHashedPassword(),
                user.getRole().name(),
                user.getCreatedAt().toString()
        );
    }

    @Override
    public User findById(long userId) {
        return userByIdMap.get(userId);
    }

    @Override
    public User findByUsername(String username) {
        if (username == null) return null;
        return userByUsernameMap.get(username.toLowerCase());
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(userByIdMap.values());
    }
}
