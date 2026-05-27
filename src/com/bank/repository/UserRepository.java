package com.bank.repository;

import com.bank.model.User;
import java.util.List;

/**
 * Interface defining CRUD operations for the User entity.
 */
public interface UserRepository {
    void save(User user);
    User findById(long userId);
    User findByUsername(String username);
    List<User> findAll();
}
