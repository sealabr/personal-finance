package com.portfolio.personalfinance.controller;

import com.portfolio.personalfinance.dto.account.AccountRequest;
import com.portfolio.personalfinance.dto.account.AccountResponse;
import com.portfolio.personalfinance.dto.account.AccountUpdateRequest;
import com.portfolio.personalfinance.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create account")
    public AccountResponse create(@Valid @RequestBody AccountRequest request) {
        return accountService.create(request);
    }

    @GetMapping
    @Operation(summary = "List active accounts with current balance")
    public List<AccountResponse> list() {
        return accountService.findAllActive();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get account by id with current balance")
    public AccountResponse getById(@PathVariable Long id) {
        return accountService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update account")
    public AccountResponse update(
            @PathVariable Long id, @Valid @RequestBody AccountUpdateRequest request) {
        return accountService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Deactivate account")
    public void deactivate(@PathVariable Long id) {
        accountService.deactivate(id);
    }
}
