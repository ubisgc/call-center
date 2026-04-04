package dk.sgc.callcenter.model.incident;

import dk.sgc.callcenter.model.alert.AlertFingerprint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Incident {

    private final UUID id;
    private final AlertFingerprint fingerprint;
    private final String teamName;
    private final String alertName;
    private final String stf;
    private final String description;
    private final Instant startsAt;
    private final Instant openedAt;

    private IncidentStatus status;
    private Instant acknowledgedAt;
    private String acknowledgedBy;
    private Instant resolvedAt;
    private final List<CallAttempt> attempts;

    public Incident(
            UUID id,
            AlertFingerprint fingerprint,
            String teamName,
            String alertName,
            String stf,
            String description,
            Instant startsAt,
            Instant openedAt
    ) {
        this.id = id;
        this.fingerprint = fingerprint;
        this.teamName = teamName;
        this.alertName = alertName;
        this.stf = stf;
        this.description = description;
        this.startsAt = startsAt;
        this.openedAt = openedAt;
        this.status = IncidentStatus.OPEN;
        this.attempts = new ArrayList<>();
    }

    public void acknowledge(String by) {
        if (status != IncidentStatus.OPEN) {
            throw new IllegalStateException(
                    "Cannot acknowledge incident in status " + status + ". Must be OPEN.");
        }
        this.status = IncidentStatus.ACKNOWLEDGED;
        this.acknowledgedAt = Instant.now();
        this.acknowledgedBy = by;
    }

    public void resolve() {
        if (status == IncidentStatus.RESOLVED) {
            throw new IllegalStateException("Incident is already RESOLVED.");
        }
        this.status = IncidentStatus.RESOLVED;
        this.resolvedAt = Instant.now();
    }

    public void recordAttempt(CallAttempt attempt) {
        this.attempts.add(attempt);
    }

    public void updateAttempt(CallAttempt updated) {
        for (int i = 0; i < attempts.size(); i++) {
            if (attempts.get(i).id().equals(updated.id())) {
                attempts.set(i, updated);
                return;
            }
        }
    }

    public int nextAttemptNumber() {
        return attempts.size() + 1;
    }

    public UUID id() { return id; }
    public AlertFingerprint fingerprint() { return fingerprint; }
    public String teamName() { return teamName; }
    public String alertName() { return alertName; }
    public String stf() { return stf; }
    public String description() { return description; }
    public IncidentStatus status() { return status; }
    public Instant startsAt() { return startsAt; }
    public Instant openedAt() { return openedAt; }
    public Instant acknowledgedAt() { return acknowledgedAt; }
    public String acknowledgedBy() { return acknowledgedBy; }
    public Instant resolvedAt() { return resolvedAt; }

    public List<CallAttempt> attempts() {
        return Collections.unmodifiableList(attempts);
    }
}
