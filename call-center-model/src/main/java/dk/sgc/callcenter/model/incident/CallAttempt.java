package dk.sgc.callcenter.model.incident;

import java.time.Instant;
import java.util.UUID;

public record CallAttempt(
        UUID id,
        int attemptNumber,
        String targetPhone,
        String targetName,
        String providerCallId,
        CallOutcome outcome,
        Instant initiatedAt,
        Instant endedAt,
        Integer durationSeconds,
        String dtmfResponse
) {}
