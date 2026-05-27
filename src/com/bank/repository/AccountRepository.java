package com.bank.repository;

import com.bank.model.Account;
import java.util.List;

/**
 * Interface defining data access operations for Accounts.
 */
public interface AccountRepository {
    void save(Account account);
    Account findByAccountNumber(String accountNumber);
    List<Account> findByUserId(long userId);
    List<Account> findAll();
    void update(Account account);
}
