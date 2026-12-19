package com.budget.dto;
import java.math.BigDecimal; import java.util.List;
public record MonthlyReportResponse(String month,BigDecimal income,BigDecimal expenses,BigDecimal balance,
 BigDecimal savingsPercentage,BigDecimal averageDailyExpenses,String highestExpenseCategory,
 List<CategoryTotal> categoryBreakdown,BigDecimal previousMonthIncome,BigDecimal previousMonthExpenses) { }
