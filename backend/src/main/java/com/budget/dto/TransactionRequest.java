package com.budget.dto;

import com.budget.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(@NotNull TransactionType type, @NotNull @DecimalMin("0.01") BigDecimal amount,
                                @NotBlank @Size(max = 500) String description,
                                @NotNull LocalDate transactionDate, @NotNull Long categoryId, Long householdId) { }
