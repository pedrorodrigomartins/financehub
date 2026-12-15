package com.pedrorodrigo.financehub.transaction;

import com.pedrorodrigo.financehub.category.Category;
import com.pedrorodrigo.financehub.category.CategoryRepository;
import com.pedrorodrigo.financehub.shared.exception.BusinessRuleException;
import com.pedrorodrigo.financehub.shared.exception.ResourceNotFoundException;
import com.pedrorodrigo.financehub.transaction.dto.CreateTransactionRequest;
import com.pedrorodrigo.financehub.transaction.dto.TransactionResponse;
import com.pedrorodrigo.financehub.transaction.dto.UpdateTransactionRequest;
import com.pedrorodrigo.financehub.user.User;
import com.pedrorodrigo.financehub.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@RequiredArgsConstructor
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public TransactionResponse createTransaction(Long userId, CreateTransactionRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + userId + " not found."));

        if (!user.isActive()) {
            throw new BusinessRuleException("Cannot create transaction for an inactive user.");
        }

        Category category = findValidCategory(userId, request.categoryId(), request.transactionType());

        Transaction tx = new Transaction(
                request.description(),
                request.amount(),
                request.transactionType(),
                request.transactionDate(),
                user,
                category
        );

        return toTransactionResponse(transactionRepository.save(tx));
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getByPeriod(Long userId, LocalDate from, LocalDate to, Pageable pageable) {
        if (from.isAfter(to)) {
            throw new BusinessRuleException("'from' must be before or equal to 'to'.");
        }

        return transactionRepository
                .findByUser_IdAndActiveTrueAndTransactionDateBetween(userId, from, to, pageable)
                .map(this::toTransactionResponse);
    }

    @Transactional
    public TransactionResponse updateTransaction(Long userId, Long transactionId, UpdateTransactionRequest request) {
        Transaction tx = findOwnedOrThrow(userId, transactionId);

        Category category = findValidCategory(userId, request.categoryId(), request.transactionType());

        tx.update(request.description(), request.amount(), request.transactionType(),
                request.transactionDate(), category);

        return toTransactionResponse(tx);
    }

    @Transactional
    public void deleteTransaction(Long userId, Long transactionId) {
        findOwnedOrThrow(userId, transactionId).deactivate();
    }

    @Transactional
    public TransactionResponse complete(Long userId, Long transactionId) {
        Transaction tx = findOwnedOrThrow(userId, transactionId);
        tx.complete();
        return toTransactionResponse(tx);
    }

    @Transactional
    public TransactionResponse cancel(Long userId, Long transactionId) {
        Transaction tx = findOwnedOrThrow(userId, transactionId);
        tx.cancel();
        return toTransactionResponse(tx);
    }

    private Category findValidCategory(Long userId, Long categoryId, TransactionType type) {
        Category category = categoryRepository.findByUser_IdAndIdAndActiveTrue(userId, categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category with id " + categoryId + " not found for user with id " + userId));

        if (!category.getCategoryType().name().equals(type.name())) {
            throw new BusinessRuleException("Category type does not match transaction type.");
        }

        return category;
    }

    private Transaction findOwnedOrThrow(Long userId, Long transactionId) {
        return transactionRepository.findByIdAndUser_IdAndActiveTrue(transactionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Transaction with id " + transactionId + " not found for user with id " + userId));
    }

    private TransactionResponse toTransactionResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getDescription(),
                t.getAmount(),
                t.getTransactionType(),
                t.getTransactionStatus(),
                t.getTransactionDate(),
                t.getCategory().getId(),
                t.getCategory().getName());
    }
}
