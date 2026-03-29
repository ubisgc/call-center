package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Request to add an on-call schedule entry")
public record SetOnCallRequest(
        @Schema(description = "ID of the team member to put on call", required = true) UUID memberId,
        @Schema(description = "Start of validity period", required = true) Instant validFrom,
        @Schema(description = "End of validity period, null for open-ended") Instant validUntil
) {}
