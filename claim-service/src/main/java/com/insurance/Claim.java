package com.insurance;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import java.math.BigDecimal;

@Entity
public class Claim extends PanacheEntity {
    @Column(name = "policy_id")
    public Long policyId;

    @Column(name = "customer_id")
    public Long customerId;

    public String status;

    @Column(name = "claim_amount")
    public BigDecimal claimAmount;

    // Constructor default dibutuhkan oleh JPA/Hibernate
    public Claim() {
    }

    public Claim(Long policyId, Long customerId, String status, BigDecimal claimAmount) {
        this.policyId = policyId;
        this.customerId = customerId;
        this.status = status;
        this.claimAmount = claimAmount;
    }
}
