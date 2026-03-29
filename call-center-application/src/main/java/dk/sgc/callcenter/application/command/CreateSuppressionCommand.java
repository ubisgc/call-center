package dk.sgc.callcenter.application.command;

import java.time.Instant;

public record CreateSuppressionCommand(
        String teamName,
        String alertNamePattern,
        String stfPattern,
        String reason,
        Instant validFrom,
        Instant validUntil
) {}
