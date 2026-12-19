package com.budget.service;

import com.budget.dto.TransactionRequest;
import com.budget.entity.*;
import com.budget.repository.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
    private final FinancialTransactionRepository transactions=mock(FinancialTransactionRepository.class);
    private final CategoryRepository categories=mock(CategoryRepository.class);
    private final UserRepository users=mock(UserRepository.class);
    private final HouseholdRepository households=mock(HouseholdRepository.class);
    private final HouseholdMemberRepository members=mock(HouseholdMemberRepository.class);
    private final TransactionService service=new TransactionService(transactions,categories,users,households,members);

    @Test
    void createsAnExpenseWithExactDecimalAmount(){
        User user=mock(User.class);when(user.getId()).thenReturn(2L);
        Category food=mock(Category.class);when(food.getName()).thenReturn("Food");when(food.getId()).thenReturn(8L);when(food.getOwner()).thenReturn(null);
        when(categories.findByIdAndTransactionType(8L,TransactionType.EXPENSE)).thenReturn(Optional.of(food));
        when(transactions.save(any(FinancialTransaction.class))).thenAnswer(call->call.getArgument(0));

        var result=service.create(user,new TransactionRequest(TransactionType.EXPENSE,new BigDecimal("25.90"),"Groceries",LocalDate.of(2026,12,17),8L,null));

        assertEquals(new BigDecimal("25.90"),result.amount());
        assertEquals("Food",result.categoryName());
        verify(transactions).save(argThat(tx->tx.getOwner()==user&&tx.getHousehold()==null&&tx.getAmount().equals(new BigDecimal("25.90"))));
    }

    @Test
    void refusesHouseholdTransactionForNonMember(){
        User user=mock(User.class);
        Household household=new Household("Private household",mock(User.class));
        Category food=mock(Category.class);when(food.getOwner()).thenReturn(null);
        when(categories.findByIdAndTransactionType(8L,TransactionType.EXPENSE)).thenReturn(Optional.of(food));
        when(households.findById(9L)).thenReturn(Optional.of(household));
        when(members.existsByHouseholdAndUser(household,user)).thenReturn(false);

        assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create(user,
                new TransactionRequest(TransactionType.EXPENSE,new BigDecimal("10.00"),"Private",LocalDate.now(),8L,9L)));
        verify(transactions,never()).save(any());
    }
}
