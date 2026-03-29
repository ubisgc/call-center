package dk.sgc.callcenter.model.oncall;

import java.util.UUID;

public record TeamMember(UUID id, String name, String phone, MemberRole role) {}
