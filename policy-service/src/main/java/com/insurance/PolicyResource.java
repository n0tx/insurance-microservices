package com.insurance;

import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

@Path("/policies")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PolicyResource {

    @Inject
    @Channel("policy-approved")
    Emitter<PolicyApprovedEvent> policyApprovedEmitter;

    @POST
    @Transactional
    public Response createPolicy(Policy policy) {
        // Risk Assessment Logic
        if (policy.age > 60 || policy.hasHighRiskDisease) {
            policy.status = "PENDING"; // Needs manual approval
        } else {
            policy.status = "APPROVED";
        }

        // Save to Database
        policy.persist();

        // If approved, send event to Kafka
        if ("APPROVED".equals(policy.status)) {
            PolicyApprovedEvent event = new PolicyApprovedEvent(policy.id, policy.customerName, policy.status);
            policyApprovedEmitter.send(event);
            System.out.println("Published to Kafka: Policy " + policy.id + " (" + policy.customerName + ") Approved");
        }

        return Response.status(Response.Status.CREATED).entity(policy).build();
    }

    @jakarta.ws.rs.GET
    public Response getAllPolicies() {
        return Response.ok(Policy.listAll()).build();
    }
}
