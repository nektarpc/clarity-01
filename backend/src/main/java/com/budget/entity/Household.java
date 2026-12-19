package com.budget.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="households")
public class Household {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=120) private String name;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="created_by", nullable=false) private User createdBy;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    protected Household() { }
    public Household(String name,User createdBy){this.name=name;this.createdBy=createdBy;}
    public Long getId(){return id;} public String getName(){return name;} public User getCreatedBy(){return createdBy;}
}
