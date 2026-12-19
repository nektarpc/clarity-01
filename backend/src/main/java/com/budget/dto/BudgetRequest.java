package com.budget.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public record BudgetRequest(@NotNull LocalDate month, Long categoryId, @NotNull @DecimalMin("0.01") BigDecimal spendingLimit, Long householdId) { }
