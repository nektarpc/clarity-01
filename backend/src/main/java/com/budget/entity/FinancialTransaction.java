package com.budget.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "financial_transactions")
public class FinancialTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User owner;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "household_id")
    private Household household;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 10)
    private TransactionType type;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 500)
    private String description;
    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false)
    private Instant updatedAt;

    protected FinancialTransaction() { }
    public FinancialTransaction(User owner, Household household, Category category, TransactionType type, BigDecimal amount, String description, LocalDate transactionDate) {
        this.owner = owner; this.household = household; this.category = category; this.type = type; this.amount = amount;
        this.description = description; this.transactionDate = transactionDate;
    }
    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public Household getHousehold() { return household; }
    public Category getCategory() { return category; }
    public TransactionType getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public LocalDate getTransactionDate() { return transactionDate; }
    public void update(Household household, Category category, TransactionType type, BigDecimal amount, String description, LocalDate date) {
        this.household = household; this.category = category; this.type = type; this.amount = amount; this.description = description; this.transactionDate = date;
    }
}
