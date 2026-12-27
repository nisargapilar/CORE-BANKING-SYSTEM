package com.nisarga.corebanking.service;

import com.nisarga.corebanking.entity.*;
import com.nisarga.corebanking.repository.*;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransferService {
  private final AccountRepository accounts;
  private final TransactionRepository transactions;
  private final JdbcTemplate jdbc;

  public TransferService(AccountRepository accounts, TransactionRepository transactions, JdbcTemplate jdbc) {
    this.accounts = accounts;
    this.transactions = transactions;
    this.jdbc = jdbc;
  }

  @Transactional
  public String transfer(String key, String from, String to, BigDecimal amount) {
    if (from.equals(to))
      throw error(HttpStatus.BAD_REQUEST, "Accounts must be different");
    if (key.isBlank() || key.length() > 100)
      throw error(HttpStatus.BAD_REQUEST, "Invalid key");

    // Lock in a fixed order to avoid deadlocks
    boolean fromFirst = from.compareTo(to) < 0;
    Account first = lock(fromFirst ? from : to);
    Account second = lock(fromFirst ? to : from);
    Account source = fromFirst ? first : second;
    Account target = fromFirst ? second : first;

    var previous = jdbc.queryForList(
        "SELECT to_account, amount FROM transfers WHERE from_account = ? AND idempotency_key = ?",
        from, key);
    if (!previous.isEmpty()) {
      var row = previous.get(0);
      if (!to.equals(row.get("to_account"))
          || amount.compareTo((BigDecimal) row.get("amount")) != 0) {
        throw error(HttpStatus.CONFLICT, "Key already used for a different transfer");
      }
      return "Already processed";
    }

    if (source.getBalance().compareTo(amount) < 0) {
      throw error(HttpStatus.BAD_REQUEST, "Insufficient balance");
    }
    source.debit(amount);
    target.credit(amount);
    transactions.save(new Transaction(source.getId(), "TRANSFER_OUT", amount, source.getBalance()));
    transactions.save(new Transaction(target.getId(), "TRANSFER_IN", amount, target.getBalance()));
    jdbc.update("INSERT INTO transfers VALUES (?, ?, ?, ?)", from, key, to, amount);
    jdbc.update("INSERT INTO audit_logs (action, details) VALUES (?, ?)",
        "TRANSFER", from + " -> " + to + " amount " + amount);
    return "Transfer successful";
  }

  private Account lock(String number) {
    return accounts.findForUpdate(number)
        .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Account not found"));
  }

  private ResponseStatusException error(HttpStatus status, String message) {
    return new ResponseStatusException(status, message);
  }
}