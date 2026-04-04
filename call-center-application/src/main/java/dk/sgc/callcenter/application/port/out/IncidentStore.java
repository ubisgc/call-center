package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.Incident;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IncidentStore {
    Optional<Incident> findActiveByFingerprint(AlertFingerprint fingerprint);
    Optional<Incident> findByFingerprintAndStartsAt(AlertFingerprint fingerprint, Instant startsAt);
    Incident save(Incident incident);
    Optional<Incident> findById(UUID id);
    PageResult<Incident> findAll(IncidentFilter filter, int page, int size);
    void update(Incident incident);
}
