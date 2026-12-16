package com.pedrorodrigo.financehub.budget.dto;

import java.time.LocalDate;

public record BudgetSummaryResponse(

        Long id,
        LocalDate budgetDate

) {}
