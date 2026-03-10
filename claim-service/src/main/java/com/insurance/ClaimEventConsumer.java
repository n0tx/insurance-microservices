package com.insurance;

import io.smallrye.reactive.messaging.annotations.Blocking;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import org.jboss.logging.Logger;
import java.math.BigDecimal;

import com.fasterxml.jackson.databind.ObjectMapper;

@ApplicationScoped
public class ClaimEventConsumer {

    private static final Logger LOG = Logger.getLogger(ClaimEventConsumer.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Incoming("policy-approved")
    @Blocking
    @Transactional
    public void process(String eventJson) {
        try {
            // Karena kita menggunakan StringDeserializer sesuai instruksi sebelumnya,
            // kita harus parse JSON string menjadi Object manual:
            PolicyApprovedEvent event = objectMapper.readValue(eventJson, PolicyApprovedEvent.class);

            LOG.info("Menerima PolicyApprovedEvent via Kafka: PolicyId = " + event.policyId + ", CustomerName = "
                    + event.customerName);

            Claim claim = new Claim();
            claim.policyId = event.policyId;
            // Kita beri ID 1L sementara, karena dari event sekarang hanya mengirim customerName
            claim.customerId = 1L; 
            claim.status = "CREATED_AUTOMATICALLY";
            claim.claimAmount = new BigDecimal("0.00"); // Contoh default amount

            claim.persist();

            LOG.info("Berhasil menyimpan data Claim ke database claim_db dengan ID: " + claim.id);

        } catch (Exception e) {
            LOG.error("Gagal memproses pesan Kafka: " + eventJson, e);
        }
    }
}
