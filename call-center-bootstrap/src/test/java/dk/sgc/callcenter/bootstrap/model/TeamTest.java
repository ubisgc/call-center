package dk.sgc.callcenter.bootstrap.model;

import dk.sgc.callcenter.model.oncall.MemberRole;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamTest {

    @Test
    void currentOnCallReturnsEntryWhenActiveAtGivenInstant() {
        Team team = teamWithOnCall(Instant.EPOCH, null);
        Instant now = Instant.now();

        Optional<OnCallEntry> result = team.currentOnCall(now);

        assertTrue(result.isPresent());
        assertEquals("Alice", result.get().member().name());
    }

    @Test
    void currentOnCallReturnsEmptyWhenEntryHasExpired() {
        Instant expiredUntil = Instant.parse("2020-01-01T00:00:00Z");
        Team team = teamWithOnCall(Instant.EPOCH, expiredUntil);
        Instant now = Instant.now();

        Optional<OnCallEntry> result = team.currentOnCall(now);

        assertTrue(result.isEmpty());
    }

    @Test
    void currentOnCallReturnsEmptyWhenEntryStartsInFuture() {
        Instant futureStart = Instant.now().plusSeconds(3600);
        Team team = teamWithOnCall(futureStart, null);

        Optional<OnCallEntry> result = team.currentOnCall(Instant.now());

        assertTrue(result.isEmpty());
    }

    @Test
    void currentOnCallReturnsEmptyWhenNoEntriesExist() {
        Team team = new Team(UUID.randomUUID(), "payments", "Payments Team", 5);

        Optional<OnCallEntry> result = team.currentOnCall(Instant.now());

        assertTrue(result.isEmpty());
    }

    private Team teamWithOnCall(Instant validFrom, Instant validUntil) {
        Team team = new Team(UUID.randomUUID(), "payments", "Payments Team", 5);
        TeamMember alice = new TeamMember(UUID.randomUUID(), "Alice", "+4512345678", MemberRole.DEVELOPER);
        OnCallEntry entry = new OnCallEntry(UUID.randomUUID(), alice, validFrom, validUntil);
        team.addScheduleEntry(entry);
        return team;
    }
}
