package com.budget.dto;
import java.math.BigDecimal; import java.time.LocalDate;
public record GoalResponse(Long id,String title,String description,BigDecimal targetAmount,BigDecimal currentSavedAmount,BigDecimal progressPercent,LocalDate deadline,String status,Long householdId) { }
