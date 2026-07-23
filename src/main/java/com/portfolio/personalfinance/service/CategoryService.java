package com.portfolio.personalfinance.service;

import com.portfolio.personalfinance.domain.Category;
import com.portfolio.personalfinance.domain.enums.CategoryType;
import com.portfolio.personalfinance.dto.category.CategoryRequest;
import com.portfolio.personalfinance.dto.category.CategoryResponse;
import com.portfolio.personalfinance.exception.BusinessException;
import com.portfolio.personalfinance.exception.ResourceNotFoundException;
import com.portfolio.personalfinance.mapper.FinanceMapper;
import com.portfolio.personalfinance.repository.CategoryRepository;
import com.portfolio.personalfinance.repository.TransactionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(
            CategoryRepository categoryRepository, TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCaseAndType(request.name(), request.type())) {
            throw new BusinessException(
                    "Category already exists for type " + request.type() + ": " + request.name());
        }

        Category category = new Category();
        category.setName(request.name().trim());
        category.setType(request.type());
        category.setDescription(request.description());
        category.setActive(true);

        return FinanceMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAllActive(CategoryType type) {
        List<Category> categories = type == null
                ? categoryRepository.findByActiveTrueOrderByNameAsc()
                : categoryRepository.findByTypeAndActiveTrueOrderByNameAsc(type);

        return categories.stream().map(FinanceMapper::toCategoryResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return FinanceMapper.toCategoryResponse(getActiveCategory(id));
    }

    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getActiveCategory(id);

        if (categoryRepository.existsByNameIgnoreCaseAndTypeAndIdNot(
                request.name(), request.type(), id)) {
            throw new BusinessException(
                    "Category already exists for type " + request.type() + ": " + request.name());
        }

        category.setName(request.name().trim());
        category.setType(request.type());
        category.setDescription(request.description());

        return FinanceMapper.toCategoryResponse(categoryRepository.save(category));
    }

    public void deactivate(Long id) {
        Category category = getActiveCategory(id);

        if (transactionRepository.existsByCategoryId(id)) {
            category.setActive(false);
            categoryRepository.save(category);
            return;
        }

        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public Category getActiveCategory(Long id) {
        return categoryRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }
}
