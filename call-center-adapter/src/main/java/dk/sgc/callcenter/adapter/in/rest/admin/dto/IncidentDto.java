package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import dk.sgc.callcenter.model.incident.IncidentStatus;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(description = "Incident details")
public record IncidentDto(
        @Schema(description = "Incident identifier") UUID id,
        @Schema(description = "Team responsible for this incident") String teamName,
        @Schema(description = "Alert name that triggered this incident") String alertName,
        @Schema(description = "Service/team/function label") String stf,
        @Schema(description = "Alert description") String description,
        @Schema(description = "Current incident status", enumeration = {"OPEN", "ACKNOWLEDGED", "RESOLVED"}) IncidentStatus status,
        @Schema(description = "When the incident was opened") Instant openedAt,
        @Schema(description = "When the incident was acknowledged") Instant acknowledgedAt,
        @Schema(description = "Who acknowledged the incident") String acknowledgedBy,
        @Schema(description = "When the incident was resolved") Instant resolvedAt,
        @Schema(description = "Call attempts made for this incident") List<CallAttemptDto> attempts
) {}
