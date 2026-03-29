package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to acknowledge an incident")
public record AcknowledgeRequest(
        @Schema(description = "Name or identifier of the person acknowledging", required = true) String acknowledgedBy
) {}
