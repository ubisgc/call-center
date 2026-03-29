package dk.sgc.callcenter.model.oncall;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class Team {

    private final UUID id;
    private String name;
    private String displayName;
    private int callCapPerHour;
    private final List<OnCallEntry> scheduleEntries;
    private final List<TeamMember> members;

    public Team(UUID id, String name, String displayName, int callCapPerHour) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.callCapPerHour = callCapPerHour;
        this.scheduleEntries = new ArrayList<>();
        this.members = new ArrayList<>();
    }

    public Team(UUID id, String name, String displayName, int callCapPerHour, List<OnCallEntry> scheduleEntries) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
        this.callCapPerHour = callCapPerHour;
        this.scheduleEntries = new ArrayList<>(scheduleEntries);
        this.members = new ArrayList<>();
    }

    public Optional<OnCallEntry> currentOnCall(Instant at) {
        return scheduleEntries.stream()
                .filter(entry -> entry.isActiveAt(at))
                .findFirst();
    }

    public UUID id() { return id; }
    public String name() { return name; }
    public String displayName() { return displayName; }
    public int callCapPerHour() { return callCapPerHour; }

    public List<OnCallEntry> scheduleEntries() {
        return Collections.unmodifiableList(scheduleEntries);
    }

    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public void setCallCapPerHour(int callCapPerHour) { this.callCapPerHour = callCapPerHour; }

    public void addScheduleEntry(OnCallEntry entry) {
        scheduleEntries.add(entry);
    }

    public void removeScheduleEntry(UUID entryId) {
        scheduleEntries.removeIf(e -> e.id().equals(entryId));
    }

    public void addMember(TeamMember member) {
        members.add(member);
    }

    public void removeMember(UUID memberId) {
        members.removeIf(m -> m.id().equals(memberId));
    }

    public Optional<TeamMember> findMember(UUID memberId) {
        return members.stream().filter(m -> m.id().equals(memberId)).findFirst();
    }

    public List<TeamMember> getMembers() {
        return Collections.unmodifiableList(members);
    }
}
