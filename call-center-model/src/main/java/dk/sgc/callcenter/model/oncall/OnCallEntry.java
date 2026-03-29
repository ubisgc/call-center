package dk.sgc.callcenter.model.oncall;

import java.time.Instant;
import java.util.UUID;

public record OnCallEntry(
        UUID id,
        TeamMember member,
        Instant validFrom,
        Instant validUntil
) {
    public boolean isActiveAt(Instant instant) {
        boolean afterStart = !instant.isBefore(validFrom);
        boolean beforeEnd = validUntil == null || instant.isBefore(validUntil);
        return afterStart && beforeEnd;
    }
}
