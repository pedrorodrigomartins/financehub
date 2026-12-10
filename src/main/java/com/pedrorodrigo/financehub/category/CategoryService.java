package com.pedrorodrigo.financehub.category;

import com.pedrorodrigo.financehub.category.dto.CategoryResponse;
import com.pedrorodrigo.financehub.category.dto.CreateCategoryRequest;
import com.pedrorodrigo.financehub.category.dto.UpdateCategoryRequest;
import com.pedrorodrigo.financehub.shared.exception.BusinessRuleException;
import com.pedrorodrigo.financehub.shared.exception.ConflictException;
import com.pedrorodrigo.financehub.shared.exception.ResourceNotFoundException;
import com.pedrorodrigo.financehub.user.User;
import com.pedrorodrigo.financehub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public CategoryResponse createCategory(Long userId, CreateCategoryRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + userId + " not found."));

        if (!user.isActive()) {
            throw new BusinessRuleException("Cannot create category for an inactive user.");
        }

        // Sem filtro de ativo: precisamos enxergar a inativa para reativá-la.
        Optional<Category> existing = categoryRepository
                .findByUser_IdAndNameAndCategoryType(userId, request.name(), request.categoryType());

        if (existing.isPresent()) {
            Category category = existing.get();
            if (category.isActive()) {
                throw new ConflictException("Category " + request.name() + " already exists");
            }
            category.reactivate();
            return toCategoryResponse(category);
        }

        return toCategoryResponse(categoryRepository.save(
                new Category(request.name(), request.categoryType(), user)));
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long userId, Long categoryId) {
        return toCategoryResponse(findActiveOrThrow(userId, categoryId));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getCategoriesByUser(Long userId) {
        return categoryRepository.findByUser_IdAndActiveTrue(userId)
                .stream()
                .map(this::toCategoryResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse updateCategory(Long userId, Long categoryId, UpdateCategoryRequest request) {
        Category category = findActiveOrThrow(userId, categoryId);

        // A checagem de duplicidade considera inativas também (a UNIQUE do banco as inclui).
        if (categoryRepository.existsByUser_IdAndNameAndCategoryTypeAndIdNot(
                userId, request.name(), request.categoryType(), categoryId)) {
            throw new ConflictException("Category with name " + request.name()
                    + " and type " + request.categoryType() + " already exists for user with id " + userId);
        }

        category.setName(request.name());
        category.setCategoryType(request.categoryType());
        return toCategoryResponse(category);
    }

    @Transactional
    public void deleteCategory(Long userId, Long categoryId) {
        findActiveOrThrow(userId, categoryId).deactivate();
    }

    private Category findActiveOrThrow(Long userId, Long categoryId) {
        return categoryRepository.findByUser_IdAndIdAndActiveTrue(userId, categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category with id " + categoryId + " not found for user with id " + userId));
    }

    private CategoryResponse toCategoryResponse(Category c) {
        return new CategoryResponse(c.getId(), c.getName(), c.getCategoryType());
    }
}
