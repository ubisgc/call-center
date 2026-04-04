package dk.sgc.callcenter.adapter.out.persistence.jpa;

import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.*;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.*;
import dk.sgc.callcenter.model.oncall.*;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.util.List;

public class EntityMapper {

    private EntityMapper() {}

    public static TeamMember toTeamMember(TeamMemberEntity e) {
        return new TeamMember(e.getId(), e.getName(), e.getPhone(), MemberRole.valueOf(e.getRole()));
    }

    public static OnCallEntry toOnCallEntry(OnCallEntryEntity e) {
        return new OnCallEntry(e.getId(), toTeamMember(e.getMember()), e.getValidFrom(), e.getValidUntil());
    }

    public static Team toTeam(TeamEntity e) {
        Team team = new Team(e.getId(), e.getName(), e.getDisplayName(), e.getCallCapPerHour());
        e.getMembers().stream()
                .map(EntityMapper::toTeamMember)
                .forEach(team::addMember);
        e.getOnCallEntries().stream()
                .map(EntityMapper::toOnCallEntry)
                .forEach(team::addScheduleEntry);
        return team;
    }

    public static CallAttempt toCallAttempt(CallAttemptEntity e) {
        return new CallAttempt(
                e.getId(),
                e.getAttemptNumber(),
                e.getTargetPhone(),
                e.getTargetName(),
                e.getProviderCallId(),
                CallOutcome.valueOf(e.getOutcome()),
                e.getInitiatedAt(),
                e.getEndedAt(),
                e.getDurationSeconds(),
                e.getDtmfResponse()
        );
    }

    public static Incident toIncident(IncidentEntity e) {
        Incident incident = new Incident(
                e.getId(),
                AlertFingerprint.from(e.getFingerprint()),
                e.getTeamName(),
                e.getAlertName(),
                e.getStf(),
                e.getDescription(),
                e.getStartedAt(),
                e.getOpenedAt()
        );
        e.getAttempts().stream()
                .map(EntityMapper::toCallAttempt)
                .forEach(incident::recordAttempt);
        if (e.getAcknowledgedBy() != null) {
            incident.acknowledge(e.getAcknowledgedBy());
        }
        if (e.getResolvedAt() != null) {
            incident.resolve();
        }
        return incident;
    }

    public static SuppressionRule toSuppressionRule(SuppressionRuleEntity e) {
        return new SuppressionRule(
                e.getId(), e.getTeamName(), e.getAlertNamePattern(),
                e.getStfPattern(), e.getReason(), e.getValidFrom(), e.getValidUntil()
        );
    }

    public static IncidentEntity fromIncident(Incident incident) {
        IncidentEntity entity = new IncidentEntity(
                incident.id(),
                incident.fingerprint().value(),
                incident.alertName(),
                incident.teamName(),
                incident.stf(),
                incident.description(),
                incident.status().name(),
                incident.startsAt(),
                incident.openedAt()
        );
        entity.setAcknowledgedAt(incident.acknowledgedAt());
        entity.setAcknowledgedBy(incident.acknowledgedBy());
        entity.setResolvedAt(incident.resolvedAt());
        return entity;
    }

    public static CallAttemptEntity fromCallAttempt(CallAttempt attempt, IncidentEntity incidentEntity) {
        CallAttemptEntity entity = new CallAttemptEntity(
                attempt.id(),
                incidentEntity,
                attempt.attemptNumber(),
                attempt.targetPhone(),
                attempt.targetName(),
                attempt.providerCallId(),
                attempt.outcome().name(),
                attempt.initiatedAt()
        );
        entity.setEndedAt(attempt.endedAt());
        entity.setDurationSeconds(attempt.durationSeconds());
        entity.setDtmfResponse(attempt.dtmfResponse());
        return entity;
    }

    public static List<CallAttemptEntity> fromCallAttempts(List<CallAttempt> attempts,
                                                            IncidentEntity incidentEntity) {
        return attempts.stream()
                .map(a -> fromCallAttempt(a, incidentEntity))
                .toList();
    }
}
