package com.budget.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity @Table(name="savings_goals")
public class SavingsGoal {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="owner_user_id", nullable=false) private User owner;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="household_id") private Household household;
    @Column(nullable=false, length=160) private String title;
    @Column(length=1000) private String description;
    @Column(name="target_amount", nullable=false, precision=15, scale=2) private BigDecimal targetAmount;
    @Column(name="current_saved_amount", nullable=false, precision=15, scale=2) private BigDecimal currentSavedAmount=BigDecimal.ZERO;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    private LocalDate deadline;
    @Column(nullable=false, length=20) private String status="ACTIVE";
    protected SavingsGoal() { }
    public SavingsGoal(User owner,Household household,String title,String description,BigDecimal target,LocalDate deadline){this.owner=owner;this.household=household;this.title=title;this.description=description;this.targetAmount=target;this.deadline=deadline;}
    public Long getId(){return id;} public User getOwner(){return owner;} public Household getHousehold(){return household;} public String getTitle(){return title;} public String getDescription(){return description;} public BigDecimal getTargetAmount(){return targetAmount;} public BigDecimal getCurrentSavedAmount(){return currentSavedAmount;} public LocalDate getDeadline(){return deadline;} public String getStatus(){return status;}
    public void update(Household household,String title,String description,BigDecimal target,LocalDate deadline){this.household=household;this.title=title;this.description=description;this.targetAmount=target;this.deadline=deadline;refreshStatus();}
    public void contribute(BigDecimal amount){this.currentSavedAmount=this.currentSavedAmount.add(amount);refreshStatus();}
    private void refreshStatus(){if(currentSavedAmount.compareTo(targetAmount)>=0)status="COMPLETED";else if("COMPLETED".equals(status))status="ACTIVE";}
}
