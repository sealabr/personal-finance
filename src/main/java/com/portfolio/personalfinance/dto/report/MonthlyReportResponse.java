package com.portfolio.personalfinance.dto.report;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record MonthlyReportResponse(
        int year,
        int month,
        LocalDate periodStart,
        LocalDate periodEnd,
        Long accountId,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netBalance,
        List<CategorySummary> byCategory
) {
}
