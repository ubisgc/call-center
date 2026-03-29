package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "team_member")
public class TeamMemberEntity {

    @Id
    UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    TeamEntity team;

    @Column(nullable = false)
    String name;

    @Column(nullable = false)
    String phone;

    @Column(nullable = false)
    String role;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    protected TeamMemberEntity() {}

    public TeamMemberEntity(UUID id, TeamEntity team, String name, String phone, String role) {
        this.id = id;
        this.team = team;
        this.name = name;
        this.phone = phone;
        this.role = role;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public TeamEntity getTeam() { return team; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }
}
