package com.insurance;

import org.eclipse.microprofile.reactive.messaging.Incoming;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.logging.Logger;

@ApplicationScoped
public class NotificationConsumer {

    private static final Logger LOGGER = Logger.getLogger(NotificationConsumer.class.getName());

    @Incoming("policy-approved")
    public void consume(String eventPayload) {
        LOGGER.info("=========================================");
        LOGGER.info("🔔 [NOTIFICATION SERVICE] EVENT RECEIVED");
        LOGGER.info("Payload: " + eventPayload);
        LOGGER.info("➡️ Mengirim Email/SMS ke Nasabah...");
        LOGGER.info("✅ Notifikasi Berhasil Terkirim!");
        LOGGER.info("=========================================");
    }
}
