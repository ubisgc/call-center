package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "incident")
public class IncidentEntity {

    @Id
    UUID id;

    @Column(nullable = false)
    String fingerprint;

    @Column(name = "alert_name", nullable = false)
    String alertName;

    @Column(name = "team_name", nullable = false)
    String teamName;

    String stf;

    String description;

    @Column(nullable = false)
    String status;

    @Column(name = "started_at", nullable = false)
    Instant startedAt;

    @Column(name = "opened_at", nullable = false)
    Instant openedAt;

    @Column(name = "acknowledged_at")
    Instant acknowledgedAt;

    @Column(name = "acknowledged_by")
    String acknowledgedBy;

    @Column(name = "resolved_at")
    Instant resolvedAt;

    @OneToMany(mappedBy = "incident", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("attempt_number ASC")
    List<CallAttemptEntity> attempts = new ArrayList<>();

    protected IncidentEntity() {}

    public IncidentEntity(UUID id, String fingerprint, String alertName, String teamName,
                           String stf, String description, String status, Instant startedAt, Instant openedAt) {
        this.id = id;
        this.fingerprint = fingerprint;
        this.alertName = alertName;
        this.teamName = teamName;
        this.stf = stf;
        this.description = description;
        this.status = status;
        this.startedAt = startedAt;
        this.openedAt = openedAt;
    }

    public UUID getId() { return id; }
    public String getFingerprint() { return fingerprint; }
    public Instant getStartedAt() { return startedAt; }
    public String getAlertName() { return alertName; }
    public String getTeamName() { return teamName; }
    public String getStf() { return stf; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public Instant getOpenedAt() { return openedAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(Instant v) { this.acknowledgedAt = v; }
    public String getAcknowledgedBy() { return acknowledgedBy; }
    public void setAcknowledgedBy(String v) { this.acknowledgedBy = v; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant v) { this.resolvedAt = v; }
    public List<CallAttemptEntity> getAttempts() { return attempts; }
}
