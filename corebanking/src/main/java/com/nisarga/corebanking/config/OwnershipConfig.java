package com.nisarga.corebanking.config;

import jakarta.servlet.http.*;
import java.util.Map;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class OwnershipConfig implements WebMvcConfigurer, HandlerInterceptor {
  private final JdbcTemplate jdbc;

  public OwnershipConfig(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(this).addPathPatterns("/api/accounts/**");
  }

  @Override
  public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
    var vars = (Map<?, ?>) req.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
    if (vars != null && vars.get("accountNumber") != null) {
      check((String) vars.get("accountNumber"), req.getUserPrincipal().getName());
    }
    return true;
  }

  public void check(String account, String user) {
    Integer count = jdbc.queryForObject(
        "SELECT count(*) FROM accounts WHERE account_number = ? AND owner = ?",
        Integer.class, account, user);
    if (count == null || count == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
    }
  }
}