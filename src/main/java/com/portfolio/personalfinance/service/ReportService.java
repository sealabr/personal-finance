package com.portfolio.personalfinance.service;

import com.portfolio.personalfinance.domain.enums.TransactionType;
import com.portfolio.personalfinance.dto.report.CategorySummary;
import com.portfolio.personalfinance.dto.report.MonthlyReportResponse;
import com.portfolio.personalfinance.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public ReportService(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    public MonthlyReportResponse monthlyReport(int year, int month, Long accountId) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();

        if (accountId != null) {
            accountService.getActiveAccount(accountId);
        }

        BigDecimal totalIncome = accountId == null
                ? transactionRepository.sumAmountByTypeAndDateBetween(
                        TransactionType.INCOME, start, end)
                : transactionRepository.sumAmountByAccountIdAndTypeAndDateBetween(
                        accountId, TransactionType.INCOME, start, end);

        BigDecimal totalExpense = accountId == null
                ? transactionRepository.sumAmountByTypeAndDateBetween(
                        TransactionType.EXPENSE, start, end)
                : transactionRepository.sumAmountByAccountIdAndTypeAndDateBetween(
                        accountId, TransactionType.EXPENSE, start, end);

        List<Object[]> rows = accountId == null
                ? transactionRepository.summarizeByCategoryAndDateBetween(start, end)
                : transactionRepository.summarizeByAccountAndCategoryAndDateBetween(
                        accountId, start, end);

        List<CategorySummary> byCategory = rows.stream()
                .map(row -> new CategorySummary(
                        (Long) row[0],
                        (String) row[1],
                        (TransactionType) row[2],
                        (BigDecimal) row[3]))
                .toList();

        return new MonthlyReportResponse(
                year,
                month,
                start,
                end,
                accountId,
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                byCategory);
    }
}
