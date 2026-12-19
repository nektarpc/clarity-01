package com.budget.dto;

import java.math.BigDecimal;
import java.util.List;
public record DashboardResponse(String month, BigDecimal income, BigDecimal expenses, BigDecimal balance,
                                List<TransactionResponse> recentTransactions) { }
