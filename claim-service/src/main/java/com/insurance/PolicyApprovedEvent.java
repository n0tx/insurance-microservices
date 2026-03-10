package com.insurance;

public class PolicyApprovedEvent {
    public Long policyId;
    public String customerName;
    public String status;

    public PolicyApprovedEvent() {
    }

    public PolicyApprovedEvent(Long policyId, String customerName, String status) {
        this.policyId = policyId;
        this.customerName = customerName;
        this.status = status;
    }
}
