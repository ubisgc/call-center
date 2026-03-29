package dk.sgc.callcenter.application.command;

import dk.sgc.callcenter.model.oncall.MemberRole;

public record AddMemberCommand(String name, String phone, MemberRole role) {}
