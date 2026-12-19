package com.budget.dto;
import java.math.BigDecimal; import java.time.LocalDate;
public record BudgetResponse(Long id, LocalDate month, Long categoryId, String categoryName, BigDecimal spendingLimit, BigDecimal spent, BigDecimal remaining, boolean warning, Long householdId) { }
