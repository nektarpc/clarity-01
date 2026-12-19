package com.budget.dto;

import com.budget.entity.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, String description,
                                 LocalDate transactionDate, Long categoryId, String categoryName, Long householdId, String householdName) { }
