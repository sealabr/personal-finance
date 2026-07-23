package com.portfolio.personalfinance.dto.category;

import com.portfolio.personalfinance.domain.enums.CategoryType;
import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        CategoryType type,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}
