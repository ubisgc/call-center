package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.application.command.AddMemberCommand;
import dk.sgc.callcenter.application.command.CreateTeamCommand;
import dk.sgc.callcenter.application.command.UpdateTeamCommand;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;

import java.util.List;
import java.util.UUID;

public interface ManageTeamUseCase {
    Team createTeam(CreateTeamCommand cmd);
    Team updateTeam(UUID id, UpdateTeamCommand cmd);
    void deleteTeam(UUID id);
    Team getTeam(UUID id);
    List<Team> listTeams();

    TeamMember addMember(UUID teamId, AddMemberCommand cmd);
    void removeMember(UUID teamId, UUID memberId);
    List<TeamMember> listMembers(UUID teamId);
}
