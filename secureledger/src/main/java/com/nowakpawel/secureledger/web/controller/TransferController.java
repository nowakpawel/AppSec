package com.nowakpawel.secureledger.web.controller;

import com.nowakpawel.secureledger.utility.TransferRequest;
import com.nowakpawel.secureledger.web.repository.Account;
import com.nowakpawel.secureledger.web.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransferController {
    private final AccountRepository accountRepository;

    @GetMapping("/accounts")
    public ResponseEntity<List<Account>> list() {
        return ResponseEntity.ok(accountRepository.findAll()); //note: entity exposed directly
    }

    @PostMapping("/transfers") //INTENTIONALLY VULNERABLE (ch1)
    @Transactional
    public ResponseEntity<String> transfer(@RequestBody TransferRequest req) {
        Account from = accountRepository.findById(req.fromId()).orElseThrow();
        Account to = accountRepository.findById(req.toId()).orElseThrow();

        from.setBalance(from.getBalance().subtract(req.amount()));
        to.setBalance(to.getBalance().add(req.amount()));

        return ResponseEntity.ok("Transfer completed");
    }
}
