package com.nisarga.corebanking.controller;

import com.nisarga.corebanking.entity.*;
import com.nisarga.corebanking.service.TransactionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts/{accountNumber}")
public class TransactionController {
  private final TransactionService service;

  public TransactionController(TransactionService service) {
    this.service = service;
  }

  public record AmountRequest(
      @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount) {
  }

  @PostMapping("/deposit")
  public Account deposit(@PathVariable String accountNumber, @Valid @RequestBody AmountRequest r) {
    return service.deposit(accountNumber, r.amount());
  }

  @PostMapping("/withdraw")
  public Account withdraw(@PathVariable String accountNumber, @Valid @RequestBody AmountRequest r) {
    return service.withdraw(accountNumber, r.amount());
  }

  @GetMapping("/transactions")
  public List<Transaction> history(@PathVariable String accountNumber) {
    return service.history(accountNumber);
  }
}