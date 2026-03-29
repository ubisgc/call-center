package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to create a new team")
public record CreateTeamRequest(
        @Schema(description = "Internal team name (unique identifier)", example = "payments", required = true) String name,
        @Schema(description = "Human-readable display name", example = "Payments Team", required = true) String displayName,
        @Schema(description = "Maximum calls allowed per hour", example = "5") int callCapPerHour
) {}
