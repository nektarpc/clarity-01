package com.budget.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="household_members", uniqueConstraints=@UniqueConstraint(name="uk_household_member",columnNames={"household_id","user_id"}))
public class HouseholdMember {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="household_id", nullable=false) private Household household;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(name="member_role",nullable=false,length=20) private String role;
    @Column(name="joined_at",insertable=false,updatable=false) private Instant joinedAt;
    protected HouseholdMember() { }
    public HouseholdMember(Household household,User user,String role){this.household=household;this.user=user;this.role=role;}
    public Long getId(){return id;} public Household getHousehold(){return household;} public User getUser(){return user;} public String getRole(){return role;}
}
