package com.pedrorodrigo.financehub.budget.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.YearMonth;

public record CreateBudgetRequest(

        @NotNull(message = "Month is required")
        YearMonth month

) {}
