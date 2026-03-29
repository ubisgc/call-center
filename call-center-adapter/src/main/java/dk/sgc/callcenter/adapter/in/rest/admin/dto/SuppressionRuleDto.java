package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Suppression rule details")
public record SuppressionRuleDto(
        @Schema(description = "Rule identifier") UUID id,
        @Schema(description = "Team name to suppress (null = all teams)") String teamName,
        @Schema(description = "Regex pattern for alert name") String alertNamePattern,
        @Schema(description = "Regex pattern for stf label (null = any)") String stfPattern,
        @Schema(description = "Reason for suppression") String reason,
        @Schema(description = "Start of suppression window") Instant validFrom,
        @Schema(description = "End of suppression window, null = indefinite") Instant validUntil
) {}
