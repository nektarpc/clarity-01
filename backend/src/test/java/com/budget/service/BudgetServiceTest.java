package com.budget.service;

import com.budget.entity.Budget;
import com.budget.entity.User;
import com.budget.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class BudgetServiceTest {
    private final BudgetRepository budgets=mock(BudgetRepository.class);
    private final CategoryRepository categories=mock(CategoryRepository.class);
    private final FinancialTransactionRepository transactions=mock(FinancialTransactionRepository.class);
    private final HouseholdRepository households=mock(HouseholdRepository.class);
    private final HouseholdMemberRepository members=mock(HouseholdMemberRepository.class);
    private final BudgetService service=new BudgetService(budgets,categories,transactions,households,members);

    @Test
    void budgetWarningStartsAtEightyPercentAndShowsRemainingAmount(){
        User user=mock(User.class);when(user.getId()).thenReturn(3L);
        LocalDate month=LocalDate.of(2026,12,1);
        Budget budget=new Budget(user,null,null,month,new BigDecimal("100.00"));
        when(members.findAllByUser(user)).thenReturn(List.of());
        when(budgets.findAllByOwnerAndHouseholdIsNullAndMonthOrderById(user,month)).thenReturn(List.of(budget));
        when(transactions.sumForBudget(3L,com.budget.entity.TransactionType.EXPENSE,month,month.withDayOfMonth(month.lengthOfMonth()),null)).thenReturn(new BigDecimal("80.00"));

        var result=service.list(user,month).getFirst();

        assertEquals(new BigDecimal("80.00"),result.spent());
        assertEquals(new BigDecimal("20.00"),result.remaining());
        assertTrue(result.warning());
    }
}
