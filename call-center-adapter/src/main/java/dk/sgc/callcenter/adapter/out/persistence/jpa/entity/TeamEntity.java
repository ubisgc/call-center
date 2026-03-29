package dk.sgc.callcenter.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "team")
public class TeamEntity {

    @Id
    UUID id;

    @Column(nullable = false, unique = true)
    String name;

    @Column(name = "display_name", nullable = false)
    String displayName;

    @Column(name = "call_cap_per_hour", nullable = false)
    int callCapPerHour;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    List<TeamMemberEntity> members = new ArrayList<>();

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    List<OnCallEntryEntity> onCallEntries = new ArrayList<>();

    protected TeamEntity() {}

    public TeamEntity(UUID id, String name, String displayName, int callCapPerHour) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.callCapPerHour = callCapPerHour;
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String v) { this.displayName = v; }
    public int getCallCapPerHour() { return callCapPerHour; }
    public void setCallCapPerHour(int v) { this.callCapPerHour = v; }
    public void setUpdatedAt(Instant v) { this.updatedAt = v; }
    public List<TeamMemberEntity> getMembers() { return members; }
    public List<OnCallEntryEntity> getOnCallEntries() { return onCallEntries; }
}
