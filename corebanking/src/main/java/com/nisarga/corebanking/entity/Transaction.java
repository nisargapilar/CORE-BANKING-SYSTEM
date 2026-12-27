package com.nisarga.corebanking.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "account_id")
  private Long accountId;
  private String type;
  private BigDecimal amount;
  @Column(name = "balance_after")
  private BigDecimal balanceAfter;
  @Column(name = "created_at")
  private Instant createdAt = Instant.now();

  protected Transaction() {
  }

  public Transaction(Long accountId, String type, BigDecimal amount, BigDecimal balanceAfter) {
    this.accountId = accountId;
    this.type = type;
    this.amount = amount;
    this.balanceAfter = balanceAfter;
  }

  public String getType() {
    return type;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public BigDecimal getBalanceAfter() {
    return balanceAfter;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}