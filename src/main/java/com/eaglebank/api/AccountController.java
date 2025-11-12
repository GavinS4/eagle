package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<?> create(Authentication auth, @Valid @RequestBody CreateBankAccountRequest req){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(subject, req));
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(accountService.list(subject));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> fetch(Authentication auth, @PathVariable String accountNumber){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(accountService.fetch(subject, accountNumber));
    }

    @PatchMapping("/{accountNumber}")
    public ResponseEntity<?> update(Authentication auth, @PathVariable String accountNumber, @Valid @RequestBody UpdateBankAccountRequest req){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(accountService.update(subject, accountNumber, req));
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<?> delete(Authentication auth, @PathVariable String accountNumber){
        String subject = (String) auth.getPrincipal();
        accountService.delete(subject, accountNumber);
        return ResponseEntity.noContent().build();
    }
}
