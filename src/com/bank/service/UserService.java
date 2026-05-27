package com.bank.service;

import com.bank.exception.AuthenticationException;
import com.bank.model.Role;
import com.bank.model.User;
import com.bank.repository.UserRepository;
import com.bank.util.HashUtil;
import com.bank.util.InputValidator;

import java.util.List;

/**
 * Service layer managing User actions: Registration, Login, and Authorization.
 */
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user.
     * Checks input validations and duplicates.
     */
    public synchronized User registerUser(String username, String password, Role role) {
        if (!InputValidator.isValidUsername(username)) {
            throw new AuthenticationException("Username must be alphanumeric and between 3-20 characters.");
        }
        if (!InputValidator.isValidPassword(password)) {
            throw new AuthenticationException("Password must be at least 6 characters, containing 1 digit and 1 special symbol.");
        }
        if (userRepository.findByUsername(username) != null) {
            throw new AuthenticationException("Username '" + username + "' is already registered.");
        }

        // Generate next ID
        long nextId = userRepository.findAll().stream()
                .mapToLong(User::getUserId)
                .max()
                .orElse(0L) + 1;

        String hashedPassword = HashUtil.hashPassword(password);
        User newUser = new User(nextId, username, hashedPassword, role);
        userRepository.save(newUser);
        return newUser;
    }

    /**
     * Authenticates a user login.
     * Returns User entity on success, throws AuthenticationException on failure.
     */
    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new AuthenticationException("Invalid username or password.");
        }

        String hashedAttempt = HashUtil.hashPassword(password);
        if (!user.getHashedPassword().equals(hashedAttempt)) {
            throw new AuthenticationException("Invalid username or password.");
        }

        return user;
    }

    /**
     * Lists all users in the system (Admin only operation).
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
