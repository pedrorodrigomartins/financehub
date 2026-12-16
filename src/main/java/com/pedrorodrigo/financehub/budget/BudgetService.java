package com.pedrorodrigo.financehub.budget;

import com.pedrorodrigo.financehub.budget.dto.*;
import com.pedrorodrigo.financehub.category.Category;
import com.pedrorodrigo.financehub.category.CategoryRepository;
import com.pedrorodrigo.financehub.category.CategoryType;
import com.pedrorodrigo.financehub.shared.exception.ConflictException;
import com.pedrorodrigo.financehub.shared.exception.ResourceNotFoundException;
import com.pedrorodrigo.financehub.user.User;
import com.pedrorodrigo.financehub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final BudgetCategoryRepository budgetCategoryRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public BudgetResponse createBudget(Long userId, CreateBudgetRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        LocalDate month = request.month().atDay(1);

        if (budgetRepository.existsByUser_IdAndBudgetDate(userId, month)) {
            throw new ConflictException("Budget already exists for " + month);
        }

        Budget budget = budgetRepository.save(new Budget(user, month));
        return toBudgetResponse(budget, List.of());
    }

    @Transactional
    public BudgetCategoryResponse addCategoryLimit(
            Long userId, Long budgetId, AddCategoryLimitRequest request) {

        Budget budget = findOwnedBudgetOrThrow(userId, budgetId);

        // ASSUMIÇÃO: método que só retorna categorias ativas
        Category category = categoryRepository
                .findByUser_IdAndIdAndActiveTrue(userId, request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with id: " + request.categoryId()));

        // ASSUMIÇÃO: enum CategoryType { INCOME, EXPENSE }
        if (category.getCategoryType() != CategoryType.EXPENSE) {
            throw new IllegalArgumentException("Budget limits only apply to expense categories");
        }

        if (budgetCategoryRepository.existsByBudget_IdAndCategory_Id(budgetId, category.getId())) {
            throw new ConflictException("Limit already exists for category id: " + category.getId());
        }

        // ASSUMIÇÃO: construtor BudgetCategory(Budget, Category, BigDecimal)
        BudgetCategory saved = budgetCategoryRepository
                .save(new BudgetCategory(budget, category, request.limitAmount()));

        return toBudgetCategoryResponse(saved);
    }

    @Transactional(readOnly = true)
    public BudgetResponse getBudget(Long userId, Long budgetId) {
        Budget budget = findOwnedBudgetOrThrow(userId, budgetId);
        List<BudgetCategory> limits = budgetCategoryRepository.findAllByBudgetIdWithCategory(budgetId);
        return toBudgetResponse(budget, limits);
    }

    @Transactional(readOnly = true)
    public List<BudgetSummaryResponse> listBudgets(Long userId) {
        return budgetRepository.findAllByUser_IdOrderByBudgetDateDesc(userId).stream()
                .map(this::toBudgetSummaryResponse)
                .toList();
    }

    @Transactional
    public BudgetCategoryResponse updateCategoryLimit(
            Long userId, Long budgetId, Long categoryId, UpdateCategoryLimitRequest request) {

        findOwnedBudgetOrThrow(userId, budgetId);

        BudgetCategory limit = findLimitOrThrow(budgetId, categoryId);

        limit.changeLimit(request.limitAmount());
        return toBudgetCategoryResponse(limit);
    }

    @Transactional
    public void removeCategoryLimit(Long userId, Long budgetId, Long categoryId) {
        findOwnedBudgetOrThrow(userId, budgetId);

        BudgetCategory limit = findLimitOrThrow(budgetId, categoryId);

        budgetCategoryRepository.delete(limit);
    }

    @Transactional
    public void deleteBudget(Long userId, Long budgetId) {
        Budget budget = findOwnedBudgetOrThrow(userId, budgetId);
        budgetRepository.delete(budget);
    }

    private BudgetCategory findLimitOrThrow(Long budgetId, Long categoryId) {
        return budgetCategoryRepository.findByBudget_IdAndCategory_Id(budgetId, categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Budget category not found for category id: " + categoryId));
    }

    private Budget findOwnedBudgetOrThrow(Long userId, Long budgetId) {
        return budgetRepository.findByIdAndUser_Id(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Budget not found with id: " + budgetId));
    }

    private BudgetResponse toBudgetResponse(Budget b, List<BudgetCategory> categories) {
        return new BudgetResponse(
                b.getId(),
                b.getBudgetDate(),
                categories.stream().map(this::toBudgetCategoryResponse).toList()
        );
    }

    private BudgetCategoryResponse toBudgetCategoryResponse(BudgetCategory bc) {
        return new BudgetCategoryResponse(
                bc.getId(),
                bc.getCategory().getId(),
                bc.getCategory().getName(),
                bc.getLimitAmount()
        );
    }

    private BudgetSummaryResponse toBudgetSummaryResponse(Budget b) {
        return new BudgetSummaryResponse(b.getId(), b.getBudgetDate());
    }
}
