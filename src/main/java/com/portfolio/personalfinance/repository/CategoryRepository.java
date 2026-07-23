package com.portfolio.personalfinance.repository;

import com.portfolio.personalfinance.domain.Category;
import com.portfolio.personalfinance.domain.enums.CategoryType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByNameIgnoreCaseAndType(String name, CategoryType type);

    boolean existsByNameIgnoreCaseAndTypeAndIdNot(String name, CategoryType type, Long id);

    List<Category> findByActiveTrueOrderByNameAsc();

    List<Category> findByTypeAndActiveTrueOrderByNameAsc(CategoryType type);

    Optional<Category> findByIdAndActiveTrue(Long id);
}
