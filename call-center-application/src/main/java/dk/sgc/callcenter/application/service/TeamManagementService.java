package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.command.AddMemberCommand;
import dk.sgc.callcenter.application.command.CreateTeamCommand;
import dk.sgc.callcenter.application.command.UpdateTeamCommand;
import dk.sgc.callcenter.application.exception.TeamNotFoundException;
import dk.sgc.callcenter.application.port.in.ManageOnCallUseCase;
import dk.sgc.callcenter.application.port.in.ManageTeamUseCase;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class TeamManagementService implements ManageTeamUseCase, ManageOnCallUseCase {

    private final TeamStore teamStore;

    public TeamManagementService(TeamStore teamStore) {
        this.teamStore = teamStore;
    }

    @Override
    public Team createTeam(CreateTeamCommand cmd) {
        Team team = new Team(UUID.randomUUID(), cmd.name(), cmd.displayName(), cmd.callCapPerHour());
        return teamStore.save(team);
    }

    @Override
    public Team updateTeam(UUID id, UpdateTeamCommand cmd) {
        Team team = teamStore.findById(id)
                .orElseThrow(() -> new TeamNotFoundException(id));

        if (cmd.displayName() != null) {
            team.setDisplayName(cmd.displayName());
        }
        if (cmd.callCapPerHour() != null) {
            team.setCallCapPerHour(cmd.callCapPerHour());
        }

        teamStore.save(team);
        return team;
    }

    @Override
    public void deleteTeam(UUID id) {
        teamStore.findById(id).orElseThrow(() -> new TeamNotFoundException(id));
        teamStore.delete(id);
    }

    @Override
    public Team getTeam(UUID id) {
        return teamStore.findById(id)
                .orElseThrow(() -> new TeamNotFoundException(id));
    }

    @Override
    public List<Team> listTeams() {
        return teamStore.findAll();
    }

    @Override
    public void setOnCall(UUID teamId, UUID memberId, Instant validFrom, Instant validUntil) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        TeamMember member = team.findMember(memberId)
                .orElseThrow(() -> new TeamNotFoundException(teamId.toString()));
        OnCallEntry entry = new OnCallEntry(UUID.randomUUID(), member, validFrom, validUntil);
        team.addScheduleEntry(entry);
        teamStore.save(team);
    }

    @Override
    public TeamMember addMember(UUID teamId, AddMemberCommand cmd) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        TeamMember member = new TeamMember(UUID.randomUUID(), cmd.name(), cmd.phone(), cmd.role());
        team.addMember(member);
        teamStore.save(team);
        return member;
    }

    @Override
    public void removeMember(UUID teamId, UUID memberId) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        team.removeMember(memberId);
        teamStore.save(team);
    }

    @Override
    public List<TeamMember> listMembers(UUID teamId) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        return team.getMembers();
    }

    @Override
    public List<OnCallEntry> getSchedule(UUID teamId) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        return team.scheduleEntries();
    }

    @Override
    public void removeScheduleEntry(UUID teamId, UUID entryId) {
        Team team = teamStore.findById(teamId)
                .orElseThrow(() -> new TeamNotFoundException(teamId));
        team.removeScheduleEntry(entryId);
        teamStore.save(team);
    }
}
