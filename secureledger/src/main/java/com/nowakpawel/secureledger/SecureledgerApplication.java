package com.nowakpawel.secureledger;

import com.nowakpawel.secureledger.web.repository.Account;
import com.nowakpawel.secureledger.web.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class SecureledgerApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecureledgerApplication.class, args);
	}

	@Bean
	CommandLineRunner seed(AccountRepository repo) {
		return args -> {
			repo.save(new Account("alice", new BigDecimal("1000.00")));
			repo.save(new Account("bob", new BigDecimal("1000.00")));
		};
	}

}
