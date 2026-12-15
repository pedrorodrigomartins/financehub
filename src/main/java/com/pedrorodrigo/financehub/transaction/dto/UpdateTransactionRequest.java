package com.pedrorodrigo.financehub.transaction.dto;

import com.pedrorodrigo.financehub.transaction.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateTransactionRequest(

        String description,
        @NotNull @DecimalMin(value = "0.00", inclusive = false) BigDecimal amount,
        @NotNull TransactionType transactionType,
        @NotNull LocalDate transactionDate,
        @NotNull Long categoryId

) {}
