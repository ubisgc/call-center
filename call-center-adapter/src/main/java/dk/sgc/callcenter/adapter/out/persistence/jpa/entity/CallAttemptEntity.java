package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "call_attempt")
public class CallAttemptEntity {

    @Id
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    IncidentEntity incident;

    @Column(name = "attempt_number", nullable = false)
    int attemptNumber;

    @Column(name = "target_phone", nullable = false)
    String targetPhone;

    @Column(name = "target_name")
    String targetName;

    @Column(name = "provider_call_id")
    String providerCallId;

    @Column(nullable = false)
    String outcome;

    @Column(name = "initiated_at", nullable = false)
    Instant initiatedAt;

    @Column(name = "ended_at")
    Instant endedAt;

    @Column(name = "duration_seconds")
    Integer durationSeconds;

    @Column(name = "dtmf_response")
    String dtmfResponse;

    protected CallAttemptEntity() {}

    public CallAttemptEntity(UUID id, IncidentEntity incident, int attemptNumber,
                              String targetPhone, String targetName, String providerCallId,
                              String outcome, Instant initiatedAt) {
        this.id = id;
        this.incident = incident;
        this.attemptNumber = attemptNumber;
        this.targetPhone = targetPhone;
        this.targetName = targetName;
        this.providerCallId = providerCallId;
        this.outcome = outcome;
        this.initiatedAt = initiatedAt;
    }

    public UUID getId() { return id; }
    public IncidentEntity getIncident() { return incident; }
    public int getAttemptNumber() { return attemptNumber; }
    public String getTargetPhone() { return targetPhone; }
    public String getTargetName() { return targetName; }
    public String getProviderCallId() { return providerCallId; }
    public String getOutcome() { return outcome; }
    public void setOutcome(String v) { this.outcome = v; }
    public Instant getInitiatedAt() { return initiatedAt; }
    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant v) { this.endedAt = v; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer v) { this.durationSeconds = v; }
    public String getDtmfResponse() { return dtmfResponse; }
    public void setDtmfResponse(String v) { this.dtmfResponse = v; }
}
