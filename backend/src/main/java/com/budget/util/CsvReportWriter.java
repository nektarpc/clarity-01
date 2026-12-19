package com.budget.util;
import com.budget.dto.MonthlyReportResponse; import java.nio.charset.StandardCharsets;
public final class CsvReportWriter{
 private CsvReportWriter(){}
 public static byte[] write(MonthlyReportResponse r){StringBuilder out=new StringBuilder("Monthly financial report\r\nMonth,").append(csv(r.month())).append("\r\nIncome,").append(r.income()).append("\r\nExpenses,").append(r.expenses()).append("\r\nBalance,").append(r.balance()).append("\r\nSavings percentage,").append(r.savingsPercentage()).append("%\r\nAverage daily expenses,").append(r.averageDailyExpenses()).append("\r\nHighest expense category,").append(csv(r.highestExpenseCategory())).append("\r\n\r\nExpense category,Amount\r\n");for(var item:r.categoryBreakdown())out.append(csv(item.category())).append(',').append(item.amount()).append("\r\n");return out.toString().getBytes(StandardCharsets.UTF_8);}
 private static String csv(String v){return "\""+v.replace("\"","\"\"")+"\"";}
}
