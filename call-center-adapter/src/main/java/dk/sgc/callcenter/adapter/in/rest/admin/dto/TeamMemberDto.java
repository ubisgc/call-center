package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import dk.sgc.callcenter.model.oncall.MemberRole;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.UUID;

@Schema(description = "Team member details")
public record TeamMemberDto(
        @Schema(description = "Member identifier") UUID id,
        @Schema(description = "Member name") String name,
        @Schema(description = "Masked phone number") String maskedPhone,
        @Schema(description = "Member role", enumeration = {"DEVELOPER", "PRODUCT_OWNER", "MANAGER"}) MemberRole role
) {}
