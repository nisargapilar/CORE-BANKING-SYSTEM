package com.nisarga.corebanking.service;

import com.nisarga.corebanking.entity.Account;
import com.nisarga.corebanking.repository.AccountRepository;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {
  private final AccountRepository repository;

  public AccountService(AccountRepository repository) {
    this.repository = repository;
  }

  public Account create(String holderName) {
    String number = String.valueOf(
        ThreadLocalRandom.current().nextLong(100_000_000_000L, 1_000_000_000_000L));
    return repository.save(new Account(number, holderName));
  }

  public Account get(String accountNumber) {
    return repository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
  }
}