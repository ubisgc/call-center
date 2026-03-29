package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to update an existing team")
public record UpdateTeamRequest(
        @Schema(description = "New display name") String displayName,
        @Schema(description = "New call cap per hour") Integer callCapPerHour
) {}
