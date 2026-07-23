package com.portfolio.personalfinance.mapper;

import com.portfolio.personalfinance.domain.Account;
import com.portfolio.personalfinance.domain.Category;
import com.portfolio.personalfinance.domain.Transaction;
import com.portfolio.personalfinance.dto.account.AccountResponse;
import com.portfolio.personalfinance.dto.category.CategoryResponse;
import com.portfolio.personalfinance.dto.transaction.TransactionResponse;
import java.math.BigDecimal;

public final class FinanceMapper {

    private FinanceMapper() {
    }

    public static AccountResponse toAccountResponse(Account account, BigDecimal currentBalance) {
        return new AccountResponse(
                account.getId(),
                account.getName(),
                account.getType(),
                account.getCurrency(),
                account.getInitialBalance(),
                currentBalance,
                account.isActive(),
                account.getCreatedAt(),
                account.getUpdatedAt());
    }

    public static CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getType(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt());
    }

    public static TransactionResponse toTransactionResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getAccount().getId(),
                transaction.getAccount().getName(),
                transaction.getCategory().getId(),
                transaction.getCategory().getName(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getTransactionDate(),
                transaction.getCreatedAt(),
                transaction.getUpdatedAt());
    }
}
