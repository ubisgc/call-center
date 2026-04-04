package dk.sgc.callcenter.model.alert;

import java.time.Instant;

public record Alert(
        AlertFingerprint fingerprint,
        String alertName,
        String team,
        String stf,
        String description,
        AlertStatus status,
        Instant startsAt,
        Instant receivedAt,
        String rawPayload
) {}
