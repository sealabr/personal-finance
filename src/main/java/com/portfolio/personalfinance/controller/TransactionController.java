package com.portfolio.personalfinance.controller;

import com.portfolio.personalfinance.dto.transaction.TransactionRequest;
import com.portfolio.personalfinance.dto.transaction.TransactionResponse;
import com.portfolio.personalfinance.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create transaction")
    public TransactionResponse create(@Valid @RequestBody TransactionRequest request) {
        return transactionService.create(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by id")
    public TransactionResponse getById(@PathVariable Long id) {
        return transactionService.findById(id);
    }

    @GetMapping
    @Operation(summary = "List transactions by account or period")
    public List<TransactionResponse> list(
            @RequestParam(required = false) Long accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate endDate) {
        if (startDate != null && endDate != null) {
            return transactionService.findByPeriod(startDate, endDate, accountId);
        }
        if (accountId != null) {
            return transactionService.findByAccount(accountId);
        }
        throw new IllegalArgumentException(
                "Provide accountId and/or startDate+endDate query parameters");
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update transaction")
    public TransactionResponse update(
            @PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
        return transactionService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete transaction")
    public void delete(@PathVariable Long id) {
        transactionService.delete(id);
    }
}
