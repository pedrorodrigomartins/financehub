package com.pedrorodrigo.financehub.budget.dto;

import java.math.BigDecimal;

public record BudgetCategoryResponse(

        Long id,
        Long categoryId,
        String categoryName,
        BigDecimal limitAmount

) {}
