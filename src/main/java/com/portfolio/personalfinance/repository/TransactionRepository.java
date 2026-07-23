package com.portfolio.personalfinance.repository;

import com.portfolio.personalfinance.domain.Transaction;
import com.portfolio.personalfinance.domain.enums.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountIdOrderByTransactionDateDescIdDesc(Long accountId);

    List<Transaction> findByTransactionDateBetweenOrderByTransactionDateDescIdDesc(
            LocalDate start, LocalDate end);

    List<Transaction> findByAccountIdAndTransactionDateBetweenOrderByTransactionDateDescIdDesc(
            Long accountId, LocalDate start, LocalDate end);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.account.id = :accountId AND t.type = :type
            """)
    BigDecimal sumAmountByAccountIdAndType(
            @Param("accountId") Long accountId, @Param("type") TransactionType type);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.type = :type
              AND t.transactionDate BETWEEN :start AND :end
            """)
    BigDecimal sumAmountByTypeAndDateBetween(
            @Param("type") TransactionType type,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.account.id = :accountId
              AND t.type = :type
              AND t.transactionDate BETWEEN :start AND :end
            """)
    BigDecimal sumAmountByAccountIdAndTypeAndDateBetween(
            @Param("accountId") Long accountId,
            @Param("type") TransactionType type,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    @Query("""
            SELECT c.id, c.name, t.type, COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            JOIN t.category c
            WHERE t.transactionDate BETWEEN :start AND :end
            GROUP BY c.id, c.name, t.type
            ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> summarizeByCategoryAndDateBetween(
            @Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("""
            SELECT c.id, c.name, t.type, COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            JOIN t.category c
            WHERE t.account.id = :accountId
              AND t.transactionDate BETWEEN :start AND :end
            GROUP BY c.id, c.name, t.type
            ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> summarizeByAccountAndCategoryAndDateBetween(
            @Param("accountId") Long accountId,
            @Param("start") LocalDate start,
            @Param("end") LocalDate end);

    boolean existsByCategoryId(Long categoryId);

    boolean existsByAccountId(Long accountId);
}
