package com.budget.dto;
import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.Size;
public record HouseholdRequest(@NotBlank @Size(max=120) String name) { }
