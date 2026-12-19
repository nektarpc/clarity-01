package com.budget.entity;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SavingsGoalTest {
    @Test
    void contributionsUpdateGoalStatusWhenTargetIsReached() {
        SavingsGoal goal = new SavingsGoal(null, null, "Emergency fund", null, new BigDecimal("500.00"), null);
        goal.contribute(new BigDecimal("200.00"));
        assertEquals("ACTIVE", goal.getStatus());
        goal.contribute(new BigDecimal("300.00"));
        assertEquals(new BigDecimal("500.00"), goal.getCurrentSavedAmount());
        assertEquals("COMPLETED", goal.getStatus());
    }
}
