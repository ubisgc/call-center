package dk.sgc.callcenter.adapter.in.rest.admin.dto;

import dk.sgc.callcenter.model.incident.CallAttempt;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.util.List;

public class AdminDtoMapper {

    private AdminDtoMapper() {}

    public static TeamDto toTeamDto(Team team) {
        List<TeamMemberDto> memberDtos = team.getMembers().stream()
                .map(AdminDtoMapper::toTeamMemberDto)
                .toList();
        return new TeamDto(team.id(), team.name(), team.displayName(), team.callCapPerHour(), memberDtos);
    }

    public static TeamMemberDto toTeamMemberDto(TeamMember member) {
        return new TeamMemberDto(member.id(), member.name(), maskPhone(member.phone()), member.role());
    }

    public static OnCallEntryDto toOnCallEntryDto(OnCallEntry entry) {
        return new OnCallEntryDto(
                entry.id(),
                toTeamMemberDto(entry.member()),
                entry.validFrom(),
                entry.validUntil()
        );
    }

    public static IncidentDto toIncidentDto(Incident incident) {
        List<CallAttemptDto> attempts = incident.attempts().stream()
                .map(AdminDtoMapper::toCallAttemptDto)
                .toList();

        return new IncidentDto(
                incident.id(),
                incident.teamName(),
                incident.alertName(),
                incident.stf(),
                incident.description(),
                incident.status(),
                incident.openedAt(),
                incident.acknowledgedAt(),
                incident.acknowledgedBy(),
                incident.resolvedAt(),
                attempts
        );
    }

    public static CallAttemptDto toCallAttemptDto(CallAttempt attempt) {
        return new CallAttemptDto(
                attempt.id(),
                attempt.attemptNumber(),
                attempt.targetName(),
                maskPhone(attempt.targetPhone()),
                attempt.providerCallId(),
                attempt.outcome(),
                attempt.initiatedAt(),
                attempt.endedAt(),
                attempt.durationSeconds(),
                attempt.dtmfResponse()
        );
    }

    public static SuppressionRuleDto toSuppressionRuleDto(SuppressionRule rule) {
        return new SuppressionRuleDto(
                rule.id(),
                rule.teamName(),
                rule.alertNamePattern(),
                rule.stfPattern(),
                rule.reason(),
                rule.validFrom(),
                rule.validUntil()
        );
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "****";
        return "****" + phone.substring(phone.length() - 4);
    }
}
