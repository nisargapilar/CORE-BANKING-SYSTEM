package com.nisarga.corebanking.service;

import com.nisarga.corebanking.entity.*;
import com.nisarga.corebanking.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransactionService {
  private final AccountRepository accounts;
  private final TransactionRepository transactions;

  public TransactionService(AccountRepository accounts, TransactionRepository transactions) {
    this.accounts = accounts;
    this.transactions = transactions;
  }

  @Transactional
  public Account deposit(String number, BigDecimal amount) {
    Account a = lock(number);
    a.credit(amount);
    transactions.save(new Transaction(a.getId(), "DEPOSIT", amount, a.getBalance()));
    return a;
  }

  @Transactional
  public Account withdraw(String number, BigDecimal amount) {
    Account a = lock(number);
    if (a.getBalance().compareTo(amount) < 0) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
    }
    a.debit(amount);
    transactions.save(new Transaction(a.getId(), "WITHDRAWAL", amount, a.getBalance()));
    return a;
  }

  public List<Transaction> history(String number) {
    Account a = accounts.findByAccountNumber(number).orElseThrow(this::notFound);
    return transactions.findByAccountIdOrderByIdDesc(a.getId());
  }

  private Account lock(String number) {
    return accounts.findForUpdate(number).orElseThrow(this::notFound);
  }

  private ResponseStatusException notFound() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
  }
}