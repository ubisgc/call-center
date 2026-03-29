package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@Schema(description = "Team representation")
public record TeamDto(
        @Schema(description = "Team identifier") UUID id,
        @Schema(description = "Internal team name", example = "payments") String name,
        @Schema(description = "Human-readable team name", example = "Payments Team") String displayName,
        @Schema(description = "Maximum calls allowed per hour", example = "5") int callCapPerHour,
        @Schema(description = "Team members") List<TeamMemberDto> members
) {}
