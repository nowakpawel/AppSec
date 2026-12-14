package com.nowakpawel.secureledger.web.controller;

import com.nowakpawel.secureledger.utility.TransferRequest;
import com.nowakpawel.secureledger.web.repository.Account;
import com.nowakpawel.secureledger.web.repository.AccountRepository;
import com.nowakpawel.secureledger.web.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
    private final TransferService transferService;
    private final AccountRepository accountRepository;

    @GetMapping("/accounts")
    public ResponseEntity<List<Account>> list() {
        return ResponseEntity.ok(accountRepository.findAll()); //note: entity exposed directly
    }

    @PostMapping("/transfers")
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequest req) {
        transferService.transfer(req);

        return ResponseEntity.ok("Transfer completed");
    }
}
