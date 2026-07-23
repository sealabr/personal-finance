package com.portfolio.personalfinance.dto.account;

import com.portfolio.personalfinance.domain.enums.AccountType;
import java.math.BigDecimal;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String name,
        AccountType type,
        String currency,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
