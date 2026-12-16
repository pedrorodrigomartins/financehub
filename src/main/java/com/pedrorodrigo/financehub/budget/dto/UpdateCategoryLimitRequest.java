package com.pedrorodrigo.financehub.budget.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record UpdateCategoryLimitRequest(

        @NotNull (message = "Category id is required")
        @Positive(message = "Limit must be positive")
        BigDecimal limitAmount

) {
}
