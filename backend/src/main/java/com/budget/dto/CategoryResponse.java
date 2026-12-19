package com.budget.dto;

import com.budget.entity.TransactionType;
public record CategoryResponse(Long id, String name, TransactionType type) { }
