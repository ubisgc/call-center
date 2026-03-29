package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "alert_event")
public class AlertEventEntity {

    @Id
    UUID id;

    @Column(nullable = false)
    String fingerprint;

    @Column(name = "alert_name", nullable = false)
    String alertName;

    @Column(nullable = false)
    String team;

    String stf;

    String description;

    @Column(nullable = false)
    String status;

    @Column(name = "raw_payload", nullable = false, columnDefinition = "TEXT")
    String rawPayload;

    @Column(name = "received_at", nullable = false)
    Instant receivedAt;

    protected AlertEventEntity() {}

    public AlertEventEntity(UUID id, String fingerprint, String alertName, String team,
                             String stf, String description, String status,
                             String rawPayload, Instant receivedAt) {
        this.id = id;
        this.fingerprint = fingerprint;
        this.alertName = alertName;
        this.team = team;
        this.stf = stf;
        this.description = description;
        this.status = status;
        this.rawPayload = rawPayload;
        this.receivedAt = receivedAt;
    }
}
