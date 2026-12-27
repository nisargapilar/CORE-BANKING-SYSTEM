package com.nisarga.corebanking.repository;

import com.nisarga.corebanking.entity.Account;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
  Optional<Account> findByAccountNumber(String accountNumber);

  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select a from Account a where a.accountNumber = :number")
  Optional<Account> findForUpdate(@org.springframework.data.repository.query.Param("number") String number);
}