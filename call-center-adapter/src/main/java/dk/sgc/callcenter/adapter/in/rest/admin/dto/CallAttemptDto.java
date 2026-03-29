package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import dk.sgc.callcenter.model.incident.CallOutcome;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Record of a single call attempt")
public record CallAttemptDto(
        @Schema(description = "Attempt identifier") UUID id,
        @Schema(description = "Attempt sequence number") int attemptNumber,
        @Schema(description = "Target person name") String targetName,
        @Schema(description = "Masked phone number") String targetPhone,
        @Schema(description = "Provider call identifier") String providerCallId,
        @Schema(description = "Call outcome", enumeration = {"INITIATED", "ANSWERED", "NO_ANSWER", "BUSY", "FAILED", "ACKNOWLEDGED", "ESCALATED"}) CallOutcome outcome,
        @Schema(description = "When the call was initiated") Instant initiatedAt,
        @Schema(description = "When the call ended") Instant endedAt,
        @Schema(description = "Call duration in seconds") Integer durationSeconds,
        @Schema(description = "DTMF digits pressed by recipient") String dtmfResponse
) {}
