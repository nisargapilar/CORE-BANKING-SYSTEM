package com.nisarga.corebanking.repository;

import com.nisarga.corebanking.entity.Transaction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  List<Transaction> findByAccountIdOrderByIdDesc(Long accountId);
}