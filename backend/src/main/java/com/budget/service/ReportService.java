package com.budget.service;

import com.budget.dto.CategoryTotal;
import com.budget.dto.MonthlyReportResponse;
import com.budget.entity.TransactionType;
import com.budget.entity.User;
import com.budget.repository.FinancialTransactionRepository;
import com.budget.repository.HouseholdMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

@Service
public class ReportService {
    private final FinancialTransactionRepository transactions;
    private final HouseholdMemberRepository members;

    public ReportService(FinancialTransactionRepository transactions, HouseholdMemberRepository members) {
        this.transactions = transactions;
        this.members = members;
    }

    @Transactional(readOnly = true)
    public MonthlyReportResponse monthly(User user, YearMonth month) {
        BigDecimal income = sum(user, TransactionType.INCOME, month);
        BigDecimal expenses = sum(user, TransactionType.EXPENSE, month);
        BigDecimal balance = income.subtract(expenses);
        BigDecimal savings = income.signum() == 0 ? BigDecimal.ZERO
                : balance.max(BigDecimal.ZERO).multiply(BigDecimal.valueOf(100)).divide(income, 2, RoundingMode.HALF_UP);
        BigDecimal daily = expenses.divide(BigDecimal.valueOf(month.lengthOfMonth()), 2, RoundingMode.HALF_UP);
        List<Long> householdIds = householdIds(user);
        var rows = householdIds.isEmpty()
                ? transactions.personalCategoryTotals(user.getId(), TransactionType.EXPENSE, month.atDay(1), month.atEndOfMonth())
                : transactions.visibleCategoryTotals(user.getId(), TransactionType.EXPENSE, month.atDay(1), month.atEndOfMonth(), householdIds);
        List<CategoryTotal> breakdown = rows.stream().map(row -> new CategoryTotal((String) row[0], (BigDecimal) row[1])).toList();
        String highest = breakdown.isEmpty() ? "None" : breakdown.getFirst().category();
        YearMonth previous = month.minusMonths(1);
        return new MonthlyReportResponse(month.toString(), income, expenses, balance, savings, daily, highest, breakdown,
                sum(user, TransactionType.INCOME, previous), sum(user, TransactionType.EXPENSE, previous));
    }

    @Transactional(readOnly = true)
    public List<MonthlyReportResponse> trends(User user, int months) {
        int count = Math.max(1, Math.min(months, 12));
        YearMonth current = YearMonth.now();
        return java.util.stream.IntStream.range(0, count).mapToObj(i -> monthly(user, current.minusMonths(count - 1L - i))).toList();
    }

    private BigDecimal sum(User user, TransactionType type, YearMonth month) {
        List<Long> ids = householdIds(user);
        return ids.isEmpty()
                ? transactions.sumPersonal(user.getId(), type, month.atDay(1), month.atEndOfMonth())
                : transactions.sumVisible(user.getId(), type, month.atDay(1), month.atEndOfMonth(), ids);
    }

    private List<Long> householdIds(User user) {
        return members.findAllByUser(user).stream().map(member -> member.getHousehold().getId()).toList();
    }
}
