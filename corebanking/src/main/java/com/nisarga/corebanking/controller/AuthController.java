package com.nisarga.corebanking.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final JdbcTemplate jdbc;
  private final BCryptPasswordEncoder passwords;
  private final JwtEncoder jwt;

  public AuthController(JdbcTemplate jdbc, BCryptPasswordEncoder passwords, JwtEncoder jwt) {
    this.jdbc = jdbc;
    this.passwords = passwords;
    this.jwt = jwt;
  }

  public record Credentials(@NotBlank @Size(max = 50) String username,
      @NotBlank @Size(min = 8, max = 64) String password) {
  }

  @PostMapping("/register")
  public Map<String, String> register(@Valid @RequestBody Credentials c) {
    try {
      jdbc.update("INSERT INTO users VALUES (?, ?)", c.username(), passwords.encode(c.password()));
    } catch (DuplicateKeyException e) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Username taken");
    }
    return Map.of("message", "Registered");
  }

  @PostMapping("/login")
  public Map<String, String> login(@Valid @RequestBody Credentials c) {
    var hashes = jdbc.queryForList(
        "SELECT password_hash FROM users WHERE username = ?", String.class, c.username());
    if (hashes.isEmpty() || !passwords.matches(c.password(), hashes.get(0))) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid login");
    }
    var claims = JwtClaimsSet.builder()
        .subject(c.username())
        .expiresAt(Instant.now().plusSeconds(3600))
        .build();
    var header = JwsHeader.with(MacAlgorithm.HS256).build();
    return Map.of("token",
        jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
  }
}