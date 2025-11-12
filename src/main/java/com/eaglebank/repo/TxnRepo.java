package com.eaglebank.repo;

import com.eaglebank.domain.Account;
import com.eaglebank.domain.Txn;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TxnRepo extends JpaRepository<Txn, String> {
    List<Txn> findByAccount(Account account);
    Optional<Txn> findByIdAndAccount(String id, Account account);
}
