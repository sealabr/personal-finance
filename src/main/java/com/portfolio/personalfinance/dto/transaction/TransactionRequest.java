package com.portfolio.personalfinance.dto.transaction;

import com.portfolio.personalfinance.domain.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull Long accountId,
        @NotNull Long categoryId,
        @NotNull TransactionType type,
        @NotNull @DecimalMin(value = "0.01", inclusive = true) BigDecimal amount,
        @Size(max = 255) String description,
        @NotNull LocalDate transactionDate
) {
}
