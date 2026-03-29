package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.model.alert.AlertFingerprint;

import java.time.Duration;
import java.util.UUID;

public interface DedupPort {
    boolean isActive(AlertFingerprint fingerprint);
    void markActive(AlertFingerprint fingerprint, UUID incidentId, Duration ttl);
    void clear(AlertFingerprint fingerprint);
}
