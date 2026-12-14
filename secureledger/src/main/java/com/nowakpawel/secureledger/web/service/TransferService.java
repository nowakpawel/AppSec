package com.nowakpawel.secureledger.web.service;

import com.nowakpawel.secureledger.utility.TransferRequest;
import com.nowakpawel.secureledger.utility.exception.AccountNotFoundException;
import com.nowakpawel.secureledger.utility.exception.InvalidTransferException;
import com.nowakpawel.secureledger.web.repository.Account;
import com.nowakpawel.secureledger.web.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {
    private static final BigDecimal LIMIT = new BigDecimal("500.00");
    private final AccountRepository repository;

    public TransferService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void transfer(TransferRequest request) {
        if (request.fromId().equals(request.toId()))
            throw new InvalidTransferException("Source and destination must differ");
        if (request.amount().compareTo(LIMIT) > 0)
            throw new InvalidTransferException("Amount exceeds the per-transfer limit");

        Account from = repository.findById(request.fromId()).orElseThrow(AccountNotFoundException::new);
        Account to = repository.findById(request.toId()).orElseThrow(AccountNotFoundException::new);

        if (from.getBalance().compareTo(request.amount()) < 0)
            throw new InvalidTransferException("Insufficient funds");

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));
    }
}
