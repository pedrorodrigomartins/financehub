package com.pedrorodrigo.financehub.transaction;

import com.pedrorodrigo.financehub.category.Category;
import com.pedrorodrigo.financehub.shared.exception.BusinessRuleException;
import com.pedrorodrigo.financehub.shared.persistence.AuditableEntity;
import com.pedrorodrigo.financehub.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "transactions")
public class Transaction extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String description;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TransactionStatus transactionStatus;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Transaction(String description, BigDecimal amount, TransactionType transactionType,
                       LocalDate transactionDate, User user, Category category) {
        this.description = description;
        this.amount = amount;
        this.transactionType = transactionType;
        this.transactionDate = transactionDate;
        this.user = user;
        this.category = category;
        this.transactionStatus = TransactionStatus.PLANNED;
    }

    public void update(String description, BigDecimal amount, TransactionType type,
                       LocalDate date, Category category) {
        this.description = description;
        this.amount = amount;
        this.transactionType = type;
        this.transactionDate = date;
        this.category = category;
    }

    public void deactivate() { this.active = false; }

    public void complete() {
        requirePlanned("complete");
        this.transactionStatus = TransactionStatus.COMPLETED;
    }

    public void cancel() {
        requirePlanned("cancel");
        this.transactionStatus = TransactionStatus.CANCELLED;
    }

    private void requirePlanned(String action) {
        if (this.transactionStatus != TransactionStatus.PLANNED) {
            throw new BusinessRuleException(
                    "Cannot " + action + " a transaction with status " + this.transactionStatus);
        }
    }
}