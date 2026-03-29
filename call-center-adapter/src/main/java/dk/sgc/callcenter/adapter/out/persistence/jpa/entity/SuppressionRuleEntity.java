package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "suppression_rule")
public class SuppressionRuleEntity {

    @Id
    UUID id;

    @Column(name = "team_name")
    String teamName;

    @Column(name = "alert_name_pattern", nullable = false)
    String alertNamePattern;

    @Column(name = "stf_pattern")
    String stfPattern;

    String reason;

    @Column(name = "valid_from", nullable = false)
    Instant validFrom;

    @Column(name = "valid_until")
    Instant validUntil;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected SuppressionRuleEntity() {}

    public SuppressionRuleEntity(UUID id, String teamName, String alertNamePattern,
                                  String stfPattern, String reason,
                                  Instant validFrom, Instant validUntil) {
        this.id = id;
        this.teamName = teamName;
        this.alertNamePattern = alertNamePattern;
        this.stfPattern = stfPattern;
        this.reason = reason;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getTeamName() { return teamName; }
    public String getAlertNamePattern() { return alertNamePattern; }
    public String getStfPattern() { return stfPattern; }
    public String getReason() { return reason; }
    public Instant getValidFrom() { return validFrom; }
    public Instant getValidUntil() { return validUntil; }
}
