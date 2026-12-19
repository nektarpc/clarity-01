package com.budget.dto;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate;
public record GoalRequest(@NotBlank @Size(max=160) String title, @Size(max=1000) String description, @NotNull @DecimalMin("0.01") BigDecimal targetAmount, LocalDate deadline, Long householdId) { }
