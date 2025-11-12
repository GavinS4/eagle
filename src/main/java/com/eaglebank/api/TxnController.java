package com.eaglebank.api;

import com.eaglebank.api.dto.CommonDtos.*;
import com.eaglebank.service.TxnService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/accounts/{accountNumber}/transactions")
public class TxnController {

    private final TxnService txnService;

    public TxnController(TxnService txnService) {
        this.txnService = txnService;
    }

    @PostMapping
    public ResponseEntity<?> create(Authentication auth, @PathVariable String accountNumber, @Valid @RequestBody CreateTransactionRequest req){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(txnService.create(subject, accountNumber, req));
    }

    @GetMapping
    public ResponseEntity<?> list(Authentication auth, @PathVariable String accountNumber){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(txnService.list(subject, accountNumber));
    }

    @GetMapping("/{txnId}")
    public ResponseEntity<?> fetch(Authentication auth, @PathVariable String accountNumber, @PathVariable String txnId){
        String subject = (String) auth.getPrincipal();
        return ResponseEntity.ok(txnService.fetch(subject, accountNumber, txnId));
    }
}
