package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.model.oncall.OnCallEntry;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ManageOnCallUseCase {
    void setOnCall(UUID teamId, UUID memberId, Instant validFrom, Instant validUntil);
    List<OnCallEntry> getSchedule(UUID teamId);
    void removeScheduleEntry(UUID teamId, UUID entryId);
}
