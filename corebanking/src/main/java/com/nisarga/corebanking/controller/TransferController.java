package com.nisarga.corebanking.controller;

import com.nisarga.corebanking.config.OwnershipConfig;
import com.nisarga.corebanking.service.TransferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {
  private final TransferService service;
  private final OwnershipConfig ownership;

  public TransferController(TransferService service, OwnershipConfig ownership) {
    this.service = service;
    this.ownership = ownership;
  }

  public record TransferRequest(
      @NotBlank String fromAccount,
      @NotBlank String toAccount,
      @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount) {
  }

  @PostMapping
  public Map<String, String> transfer(@RequestHeader("Idempotency-Key") String key,
      @Valid @RequestBody TransferRequest r,
      Principal user) {
    ownership.check(r.fromAccount(), user.getName());
    return Map.of("message",
        service.transfer(key, r.fromAccount(), r.toAccount(), r.amount()));
  }
}