package com.portfolio.personalfinance.service;

import com.portfolio.personalfinance.domain.Account;
import com.portfolio.personalfinance.domain.Category;
import com.portfolio.personalfinance.domain.Transaction;
import com.portfolio.personalfinance.domain.enums.CategoryType;
import com.portfolio.personalfinance.domain.enums.TransactionType;
import com.portfolio.personalfinance.dto.transaction.TransactionRequest;
import com.portfolio.personalfinance.dto.transaction.TransactionResponse;
import com.portfolio.personalfinance.exception.BusinessException;
import com.portfolio.personalfinance.exception.ResourceNotFoundException;
import com.portfolio.personalfinance.mapper.FinanceMapper;
import com.portfolio.personalfinance.repository.TransactionRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final CategoryService categoryService;

    public TransactionService(
            TransactionRepository transactionRepository,
            AccountService accountService,
            CategoryService categoryService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.categoryService = categoryService;
    }

    public TransactionResponse create(TransactionRequest request) {
        Account account = accountService.getActiveAccount(request.accountId());
        Category category = categoryService.getActiveCategory(request.categoryId());
        validateCategoryMatchesType(category, request.type());

        Transaction transaction = new Transaction();
        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setDescription(request.description());
        transaction.setTransactionDate(request.transactionDate());

        Transaction saved = transactionRepository.save(transaction);
        return FinanceMapper.toTransactionResponse(saved);
    }

    @Transactional(readOnly = true)
    public TransactionResponse findById(Long id) {
        return FinanceMapper.toTransactionResponse(getTransaction(id));
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findByAccount(Long accountId) {
        accountService.getActiveAccount(accountId);
        return transactionRepository
                .findByAccountIdOrderByTransactionDateDescIdDesc(accountId)
                .stream()
                .map(FinanceMapper::toTransactionResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransactionResponse> findByPeriod(LocalDate start, LocalDate end, Long accountId) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }

        List<Transaction> transactions;
        if (accountId != null) {
            accountService.getActiveAccount(accountId);
            transactions = transactionRepository
                    .findByAccountIdAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(
                            accountId, start, end);
        } else {
            transactions = transactionRepository
                    .findByTransactionDateBetweenOrderByTransactionDateDescIdDesc(start, end);
        }

        return transactions.stream().map(FinanceMapper::toTransactionResponse).toList();
    }

    public TransactionResponse update(Long id, TransactionRequest request) {
        Transaction transaction = getTransaction(id);
        Account account = accountService.getActiveAccount(request.accountId());
        Category category = categoryService.getActiveCategory(request.categoryId());
        validateCategoryMatchesType(category, request.type());

        transaction.setAccount(account);
        transaction.setCategory(category);
        transaction.setType(request.type());
        transaction.setAmount(request.amount());
        transaction.setDescription(request.description());
        transaction.setTransactionDate(request.transactionDate());

        return FinanceMapper.toTransactionResponse(transactionRepository.save(transaction));
    }

    public void delete(Long id) {
        Transaction transaction = getTransaction(id);
        transactionRepository.delete(transaction);
    }

    private Transaction getTransaction(Long id) {
        return transactionRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found: " + id));
    }

    private void validateCategoryMatchesType(Category category, TransactionType type) {
        boolean incomeMismatch =
                type == TransactionType.INCOME && category.getType() != CategoryType.INCOME;
        boolean expenseMismatch =
                type == TransactionType.EXPENSE && category.getType() != CategoryType.EXPENSE;

        if (incomeMismatch || expenseMismatch) {
            throw new BusinessException(
                    "Category type " + category.getType()
                            + " does not match transaction type " + type);
        }
    }
}
