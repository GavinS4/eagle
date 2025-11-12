package com.eaglebank.service;

import com.eaglebank.api.Mapper;
import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.domain.Account;
import com.eaglebank.domain.Txn;
import com.eaglebank.domain.User;
import com.eaglebank.repo.AccountRepo;
import com.eaglebank.repo.TxnRepo;
import com.eaglebank.repo.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class TxnService {

    private final TxnRepo txnRepo;
    private final AccountRepo accountRepo;
    private final UserRepo userRepo;
    private final IdGen idGen;

    private static final Pattern TXN_P = Pattern.compile("^tan-[A-Za-z0-9]+$");

    public TxnService(TxnRepo txnRepo, AccountRepo accountRepo, UserRepo userRepo, IdGen idGen) {
        this.txnRepo = txnRepo;
        this.accountRepo = accountRepo;
        this.userRepo = userRepo;
        this.idGen = idGen;
    }

    private Account requireOwnedAccount(String authUserId, String accountNumber){
        Account a = accountRepo.findById(accountNumber)
                .orElseThrow(() -> new UserService.NotFoundException("Bank account was not found"));
        if (!a.getUser().getId().equals(authUserId)) {
            throw new SecurityException("Forbidden");
        }
        return a;
    }

    @Transactional
    public TransactionResponse create(String authUserId, String accountNumber, CreateTransactionRequest req){
        Account a = requireOwnedAccount(authUserId, accountNumber);
        if (!"GBP".equals(req.currency)) throw new IllegalArgumentException("Only GBP supported");
        BigDecimal newBal = a.getBalance();
        if ("deposit".equals(req.type)) {
            newBal = newBal.add(req.amount);
        } else if ("withdrawal".equals(req.type)) {
            if (newBal.compareTo(req.amount) < 0) throw new UnprocessableException("Insufficient funds to process transaction");
            newBal = newBal.subtract(req.amount);
        } else throw new IllegalArgumentException("Invalid type");

        a.setBalance(newBal);
        a.setUpdatedTimestamp(OffsetDateTime.now());

        User u = userRepo.findById(authUserId).orElseThrow(() -> new UserService.NotFoundException("User not found"));
        Txn t = new Txn();
        t.setId(idGen.txnId());
        t.setAmount(req.amount);
        t.setCurrency(req.currency);
        t.setType(req.type);
        t.setReference(req.reference);
        t.setAccount(a);
        t.setUser(u);
        t.setCreatedTimestamp(OffsetDateTime.now());
        txnRepo.save(t);
        return Mapper.toTxnResponse(t);
    }

    @Transactional(readOnly = true)
    public ListTransactionsResponse list(String authUserId, String accountNumber){
        Account a = requireOwnedAccount(authUserId, accountNumber);
        List<Txn> txns = txnRepo.findByAccount(a);
        ListTransactionsResponse r = new ListTransactionsResponse();
        r.transactions = txns.stream().map(Mapper::toTxnResponse).toList();
        return r;
    }

    @Transactional(readOnly = true)
    public TransactionResponse fetch(String authUserId, String accountNumber, String txnId){
        if (!TXN_P.matcher(txnId).matches()) throw new UserService.NotFoundException("Transaction was not found");
        Account a = requireOwnedAccount(authUserId, accountNumber);
        Txn t = txnRepo.findByIdAndAccount(txnId, a)
                .orElseThrow(() -> new UserService.NotFoundException("Transaction was not found"));
        return Mapper.toTxnResponse(t);
    }

    public static class UnprocessableException extends RuntimeException { public UnprocessableException(String m){super(m);}}
}
