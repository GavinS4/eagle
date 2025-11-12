package com.eaglebank.repo;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepo extends JpaRepository<Account, String> {
    List<Account> findByUser(User user);
    Optional<Account> findByAccountNumberAndUser(String accountNumber, User user);
    boolean existsByUser(User user);
}
