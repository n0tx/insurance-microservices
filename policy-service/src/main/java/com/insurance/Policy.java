package com.insurance;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;

@Entity
public class Policy extends PanacheEntity {
    @Column(name = "customer_name")
    public String customerName;

    public int age;

    @Column(name = "has_high_risk_disease")
    public boolean hasHighRiskDisease;
    public String status; // APPROVED, PENDING, REJECTED
}
