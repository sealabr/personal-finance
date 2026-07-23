package com.portfolio.personalfinance.dto.report;

import com.portfolio.personalfinance.domain.enums.TransactionType;
import java.math.BigDecimal;

public record CategorySummary(
        Long categoryId,
        String categoryName,
        TransactionType type,
        BigDecimal total
) {
}
