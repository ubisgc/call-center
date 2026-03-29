package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "On-call schedule entry")
public record OnCallEntryDto(
        @Schema(description = "Entry identifier") UUID id,
        @Schema(description = "Team member on call") TeamMemberDto member,
        @Schema(description = "Start of validity period") Instant validFrom,
        @Schema(description = "End of validity period, null means open-ended") Instant validUntil
) {}
