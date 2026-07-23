package com.portfolio.personalfinance.dto.account;

import com.portfolio.personalfinance.domain.enums.AccountType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AccountUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull AccountType type,
        @Size(min = 3, max = 3) String currency,
        @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal initialBalance
) {
}
