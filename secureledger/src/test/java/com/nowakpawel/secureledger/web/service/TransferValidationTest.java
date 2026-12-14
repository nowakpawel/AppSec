package com.nowakpawel.secureledger.web.service;

import com.nowakpawel.secureledger.web.repository.Account;
import com.nowakpawel.secureledger.web.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
class TransferValidationTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AccountRepository accountRepository;

    private Account poor;
    private Account rich;

    @BeforeEach
    void setUp() {
        poor = accountRepository.save(new Account("poor", new BigDecimal("50.00")));
        rich = accountRepository.save(new Account("rich", new BigDecimal("50.00")));
    }

    @Test
    void negativeAmountIsRejected() throws Exception {
        transfer(poor.getId(), rich.getId(), "-10").andExpect(status().isBadRequest());
    }

    @Test
    void amountAboveTheLimitIsRejectedByLimitRule() throws Exception {
        transfer(poor.getId(), rich.getId(), "900")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Amount exceeds the per-transfer limit"));
    }

    @Test
    void insufficientFundsIsRejectedAndBalanceUnchanged() throws Exception {
        transfer(poor.getId(), rich.getId(), "60") //under limit, over balance
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Insufficient funds"));
        assertThat(accountRepository.findById(poor.getId()).orElseThrow().getBalance())
                .isEqualByComparingTo("50.00");
    }

    @Test
    void selfTransferIsRejected() throws Exception {
        transfer(poor.getId(), poor.getId(), "10").andExpect(status().isUnprocessableContent());
    }

    @Test
    void unknownSourceReturns404() throws Exception {
        transfer(99999L, rich.getId(), "10")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Account not found"));
    }

    private ResultActions transfer(Long from, Long to, String amount) throws Exception {
        String body = """
                {"fromId": %d, "toId": %d, "amount": %s}
               """.formatted(from, to, amount);
        return mockMvc.perform(post("/api/transfers")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }
}