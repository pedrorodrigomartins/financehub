package com.pedrorodrigo.financehub.budget.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AddCategoryLimitRequest(

        @NotNull(message = "Category id is required")
        Long categoryId,

        @NotNull(message = "Limit amount is required")
        @Positive(message = "Limit must be positive")
        BigDecimal limitAmount

) {}
