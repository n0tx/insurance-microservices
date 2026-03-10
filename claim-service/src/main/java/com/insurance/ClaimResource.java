package com.insurance;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/claims")
public class ClaimResource {

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public java.util.List<Claim> getAllClaims() {
        return Claim.listAll();
    }
}
