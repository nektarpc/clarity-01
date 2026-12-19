package com.budget.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="budgets")
public class Budget {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="owner_user_id", nullable=false) private User owner;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="household_id") private Household household;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id") private Category category;
    @Column(name="budget_month", nullable=false) private LocalDate month;
    @Column(name="spending_limit", nullable=false, precision=15, scale=2) private BigDecimal spendingLimit;
    protected Budget() { }
    public Budget(User owner, Household household, Category category, LocalDate month, BigDecimal limit) { this.owner=owner; this.household=household; this.category=category; this.month=month; this.spendingLimit=limit; }
    public Long getId(){return id;} public User getOwner(){return owner;} public Household getHousehold(){return household;} public Category getCategory(){return category;} public LocalDate getMonth(){return month;} public BigDecimal getSpendingLimit(){return spendingLimit;}
    public void update(Household household,Category category, LocalDate month, BigDecimal limit){this.household=household;this.category=category;this.month=month;this.spendingLimit=limit;}
}
