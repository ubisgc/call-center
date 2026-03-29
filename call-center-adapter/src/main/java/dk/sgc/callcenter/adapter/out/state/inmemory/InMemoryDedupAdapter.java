package dk.sgc.callcenter.adapter.out.state.inmemory;

import dk.sgc.callcenter.application.port.out.DedupPort;
import dk.sgc.callcenter.model.alert.AlertFingerprint;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryDedupAdapter implements DedupPort {

    private record DedupEntry(UUID incidentId, Instant expiresAt) {}

    private final Map<String, DedupEntry> activeFingerprints = new ConcurrentHashMap<>();

    @Override
    public boolean isActive(AlertFingerprint fingerprint) {
        purgeExpiredEntries();
        DedupEntry entry = activeFingerprints.get(fingerprint.value());
        return entry != null && entry.expiresAt().isAfter(Instant.now());
    }

    @Override
    public void markActive(AlertFingerprint fingerprint, UUID incidentId, Duration ttl) {
        Instant expiresAt = Instant.now().plus(ttl);
        activeFingerprints.put(fingerprint.value(), new DedupEntry(incidentId, expiresAt));
    }

    @Override
    public void clear(AlertFingerprint fingerprint) {
        activeFingerprints.remove(fingerprint.value());
    }

    private void purgeExpiredEntries() {
        Instant now = Instant.now();
        activeFingerprints.entrySet().removeIf(entry -> !entry.getValue().expiresAt().isAfter(now));
    }
}
