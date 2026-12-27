package com.nisarga.corebanking.controller;

import com.nisarga.corebanking.entity.Account;
import com.nisarga.corebanking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
  private final AccountService service;
  private final JdbcTemplate jdbc;

  public AccountController(AccountService service, JdbcTemplate jdbc) {
    this.service = service;
    this.jdbc = jdbc;
  }

  public record CreateRequest(@NotBlank @Size(max = 100) String holderName) {
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @Transactional
  public Account create(@Valid @RequestBody CreateRequest request, Principal user) {
    Account a = service.create(request.holderName());
    jdbc.update("UPDATE accounts SET owner = ? WHERE account_number = ?",
        user.getName(), a.getAccountNumber());
    return a;
  }

  @GetMapping
  public List<String> list(Principal user) {
    return jdbc.queryForList("SELECT account_number FROM accounts WHERE owner = ?",
        String.class, user.getName());
  }

  @GetMapping("/{accountNumber}")
  public Account get(@PathVariable String accountNumber) {
    return service.get(accountNumber);
  }
}