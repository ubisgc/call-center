package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import dk.sgc.callcenter.model.oncall.MemberRole;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public record AddMemberRequest(
        @Schema(description = "Full name") String name,
        @Schema(description = "Phone number in E.164 format") String phone,
        @Schema(description = "Member role", enumeration = {"DEVELOPER", "PRODUCT_OWNER", "MANAGER"}) MemberRole role
) {}
