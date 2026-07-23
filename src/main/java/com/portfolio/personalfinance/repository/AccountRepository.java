package com.portfolio.personalfinance.repository;

import com.portfolio.personalfinance.domain.Account;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Account> findByActiveTrueOrderByNameAsc();

    Optional<Account> findByIdAndActiveTrue(Long id);
}
