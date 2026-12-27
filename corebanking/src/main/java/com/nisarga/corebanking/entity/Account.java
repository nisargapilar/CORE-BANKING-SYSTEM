package com.nisarga.corebanking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "accounts")
public class Account {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "account_number", nullable = false, unique = true, length = 12)
  private String accountNumber;

  @Column(name = "holder_name", nullable = false, length = 100)
  private String holderName;

  @Column(nullable = false, precision = 19, scale = 2)
  private BigDecimal balance = new BigDecimal("0.00");

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  protected Account() {
  }

  public Account(String accountNumber, String holderName) {
    this.accountNumber = accountNumber;
    this.holderName = holderName;
  }

  public String getAccountNumber() {
    return accountNumber;
  }

  public String getHolderName() {
    return holderName;
  }

  public BigDecimal getBalance() {
    return balance;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Long getId() {
    return id;
  }

  public void credit(BigDecimal amount) {
    balance = balance.add(amount);
  }

  public void debit(BigDecimal amount) {
    balance = balance.subtract(amount);
  }
}