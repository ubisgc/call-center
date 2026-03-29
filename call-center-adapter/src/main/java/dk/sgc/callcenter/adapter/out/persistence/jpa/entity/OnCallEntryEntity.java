package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "on_call_entry")
public class OnCallEntryEntity {

    @Id
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    TeamEntity team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_member_id", nullable = false)
    TeamMemberEntity member;

    @Column(name = "valid_from", nullable = false)
    Instant validFrom;

    @Column(name = "valid_until")
    Instant validUntil;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected OnCallEntryEntity() {}

    public OnCallEntryEntity(UUID id, TeamEntity team, TeamMemberEntity member,
                              Instant validFrom, Instant validUntil) {
        this.id = id;
        this.team = team;
        this.member = member;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public TeamMemberEntity getMember() { return member; }
    public Instant getValidFrom() { return validFrom; }
    public Instant getValidUntil() { return validUntil; }
}
