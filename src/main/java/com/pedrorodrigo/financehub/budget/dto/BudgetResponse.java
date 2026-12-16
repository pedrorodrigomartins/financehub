package com.pedrorodrigo.financehub.budget.dto;

import java.time.LocalDate;
import java.util.List;

public record BudgetResponse(

        Long id,
        LocalDate budgetDate,
        List<BudgetCategoryResponse> categories

) {}

