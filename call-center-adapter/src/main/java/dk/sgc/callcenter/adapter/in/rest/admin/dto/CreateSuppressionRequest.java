package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Request to create a suppression rule")
public record CreateSuppressionRequest(
        @Schema(description = "Team to suppress alerts for (null = all teams)") String teamName,
        @Schema(description = "Regex pattern matching alert names", required = true, example = ".*DiskFull.*") String alertNamePattern,
        @Schema(description = "Regex pattern for stf label (null = any stf)") String stfPattern,
        @Schema(description = "Reason for suppression", example = "Planned maintenance") String reason,
        @Schema(description = "Start of suppression window", required = true) Instant validFrom,
        @Schema(description = "End of suppression window (null = indefinite)") Instant validUntil
) {}
