package com.budget.service;

import com.budget.entity.TransactionType;
import com.budget.entity.User;
import com.budget.repository.FinancialTransactionRepository;
import com.budget.repository.HouseholdMemberRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {
    private final FinancialTransactionRepository repository = mock(FinancialTransactionRepository.class);
    private final HouseholdMemberRepository members = mock(HouseholdMemberRepository.class);
    private final ReportService service = new ReportService(repository, members);
    private final User user = mock(User.class);

    ReportServiceTest() { when(user.getId()).thenReturn(17L); }

    @Test
    void reportHandlesNoIncomeWithoutDividingByZero() {
        YearMonth month = YearMonth.of(2025, 2);
        when(repository.sumPersonal(eq(17L), any(), any(LocalDate.class), any(LocalDate.class))).thenReturn(BigDecimal.ZERO);
        when(repository.personalCategoryTotals(eq(17L), eq(TransactionType.EXPENSE), any(), any())).thenReturn(List.of());

        var report = service.monthly(user, month);

        assertEquals(BigDecimal.ZERO, report.income());
        assertEquals(BigDecimal.ZERO, report.savingsPercentage());
        assertEquals("None", report.highestExpenseCategory());
        assertEquals(2, report.averageDailyExpenses().scale());
    }

    @Test
    void reportCalculatesMonthlyBalanceSavingsAndCategoryBreakdown() {
        YearMonth month = YearMonth.of(2025, 2);
        when(repository.sumPersonal(eq(17L), eq(TransactionType.INCOME), eq(month.atDay(1)), eq(month.atEndOfMonth())))
                .thenReturn(new BigDecimal("2000.00"));
        when(repository.sumPersonal(eq(17L), eq(TransactionType.EXPENSE), eq(month.atDay(1)), eq(month.atEndOfMonth())))
                .thenReturn(new BigDecimal("800.00"));
        when(repository.sumPersonal(eq(17L), eq(TransactionType.INCOME), eq(month.minusMonths(1).atDay(1)), eq(month.minusMonths(1).atEndOfMonth())))
                .thenReturn(new BigDecimal("1800.00"));
        when(repository.sumPersonal(eq(17L), eq(TransactionType.EXPENSE), eq(month.minusMonths(1).atDay(1)), eq(month.minusMonths(1).atEndOfMonth())))
                .thenReturn(new BigDecimal("900.00"));
        when(repository.personalCategoryTotals(eq(17L), eq(TransactionType.EXPENSE), eq(month.atDay(1)), eq(month.atEndOfMonth())))
                .thenReturn(List.of(new Object[]{"Food", new BigDecimal("500.00")}, new Object[]{"Travel", new BigDecimal("300.00")}));

        var report = service.monthly(user, month);

        assertEquals(new BigDecimal("1200.00"), report.balance());
        assertEquals(new BigDecimal("60.00"), report.savingsPercentage());
        assertEquals(new BigDecimal("28.57"), report.averageDailyExpenses());
        assertEquals("Food", report.highestExpenseCategory());
        assertEquals(2, report.categoryBreakdown().size());
    }
}
