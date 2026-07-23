package com.portfolio.personalfinance.service;

import com.portfolio.personalfinance.domain.Account;
import com.portfolio.personalfinance.domain.enums.TransactionType;
import com.portfolio.personalfinance.dto.account.AccountRequest;
import com.portfolio.personalfinance.dto.account.AccountResponse;
import com.portfolio.personalfinance.dto.account.AccountUpdateRequest;
import com.portfolio.personalfinance.exception.BusinessException;
import com.portfolio.personalfinance.exception.ResourceNotFoundException;
import com.portfolio.personalfinance.mapper.FinanceMapper;
import com.portfolio.personalfinance.repository.AccountRepository;
import com.portfolio.personalfinance.repository.TransactionRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(
            AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public AccountResponse create(AccountRequest request) {
        if (accountRepository.existsByNameIgnoreCase(request.name())) {
            throw new BusinessException("Account name already exists: " + request.name());
        }

        Account account = new Account();
        account.setName(request.name().trim());
        account.setType(request.type());
        account.setCurrency(normalizeCurrency(request.currency()));
        account.setInitialBalance(request.initialBalance());
        account.setActive(true);

        Account saved = accountRepository.save(account);
        return FinanceMapper.toAccountResponse(saved, saved.getInitialBalance());
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> findAllActive() {
        return accountRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(account -> FinanceMapper.toAccountResponse(account, calculateBalance(account)))
                .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse findById(Long id) {
        Account account = getActiveAccount(id);
        return FinanceMapper.toAccountResponse(account, calculateBalance(account));
    }

    public AccountResponse update(Long id, AccountUpdateRequest request) {
        Account account = getActiveAccount(id);

        if (accountRepository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new BusinessException("Account name already exists: " + request.name());
        }

        account.setName(request.name().trim());
        account.setType(request.type());
        account.setCurrency(normalizeCurrency(request.currency()));
        account.setInitialBalance(request.initialBalance());

        Account saved = accountRepository.save(account);
        return FinanceMapper.toAccountResponse(saved, calculateBalance(saved));
    }

    public void deactivate(Long id) {
        Account account = getActiveAccount(id);
        account.setActive(false);
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Account getActiveAccount(Long id) {
        return accountRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
    }

    @Transactional(readOnly = true)
    public BigDecimal calculateBalance(Account account) {
        BigDecimal income = transactionRepository.sumAmountByAccountIdAndType(
                account.getId(), TransactionType.INCOME);
        BigDecimal expense = transactionRepository.sumAmountByAccountIdAndType(
                account.getId(), TransactionType.EXPENSE);
        return account.getInitialBalance().add(income).subtract(expense);
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) {
            return "USD";
        }
        return currency.trim().toUpperCase();
    }
}
