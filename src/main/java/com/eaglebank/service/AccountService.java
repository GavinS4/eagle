package com.eaglebank.service;

import com.eaglebank.api.Mapper;
import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.domain.Account;
import com.eaglebank.domain.User;
import com.eaglebank.repo.AccountRepo;
import com.eaglebank.repo.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class AccountService {
    private final AccountRepo accountRepo;
    private final UserRepo userRepo;
    private final IdGen idGen;

    private static final Pattern ACC_P = Pattern.compile("^01\d{6}$");

    public AccountService(AccountRepo accountRepo, UserRepo userRepo, IdGen idGen) {
        this.accountRepo = accountRepo;
        this.userRepo = userRepo;
        this.idGen = idGen;
    }

    @Transactional
    public BankAccountResponse create(String authUserId, CreateBankAccountRequest req){
        User u = userRepo.findById(authUserId).orElseThrow(() -> new UserService.NotFoundException("User not found"));
        Account a = new Account();
        a.setAccountNumber(idGen.accountNumber());
        a.setName(req.name);
        a.setAccountType(req.accountType);
        a.setCurrency("GBP");
        a.setBalance(BigDecimal.ZERO);
        a.setUser(u);
        a.setCreatedTimestamp(OffsetDateTime.now());
        a.setUpdatedTimestamp(a.getCreatedTimestamp());
        accountRepo.save(a);
        return Mapper.toAccountResponse(a);
    }

    @Transactional(readOnly = true)
    public ListBankAccountsResponse list(String authUserId){
        User u = userRepo.findById(authUserId).orElseThrow(() -> new UserService.NotFoundException("User not found"));
        List<Account> list = accountRepo.findByUser(u);
        return Mapper.listAccounts(list);
    }

    @Transactional(readOnly = true)
    public Account requireOwned(String authUserId, String accountNumber){
        if (!ACC_P.matcher(accountNumber).matches()) {
            throw new IllegalArgumentException("Invalid account number format");
        }
        Account a = accountRepo.findById(accountNumber)
                .orElseThrow(() -> new UserService.NotFoundException("Bank account was not found"));
        if (!a.getUser().getId().equals(authUserId)) {
            throw new SecurityException("Forbidden");
        }
        return a;
    }

    @Transactional(readOnly = true)
    public BankAccountResponse fetch(String authUserId, String accountNumber){
        return Mapper.toAccountResponse(requireOwned(authUserId, accountNumber));
    }

    @Transactional
    public BankAccountResponse update(String authUserId, String accountNumber, UpdateBankAccountRequest req){
        Account a = requireOwned(authUserId, accountNumber);
        if (req.name != null) a.setName(req.name);
        if (req.accountType != null) a.setAccountType(req.accountType);
        a.setUpdatedTimestamp(OffsetDateTime.now());
        return Mapper.toAccountResponse(a);
    }

    @Transactional
    public void delete(String authUserId, String accountNumber){
        Account a = requireOwned(authUserId, accountNumber);
        accountRepo.delete(a);
    }
}
