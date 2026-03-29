package dk.sgc.callcenter.adapter.in.rest.admin;

import dk.sgc.callcenter.adapter.in.rest.admin.dto.AddMemberRequest;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.AdminDtoMapper;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.CreateTeamRequest;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.TeamDto;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.TeamMemberDto;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.UpdateTeamRequest;
import dk.sgc.callcenter.application.command.AddMemberCommand;
import dk.sgc.callcenter.application.command.CreateTeamCommand;
import dk.sgc.callcenter.application.command.UpdateTeamCommand;
import dk.sgc.callcenter.application.port.in.ManageTeamUseCase;
import dk.sgc.callcenter.model.oncall.Team;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@Path("/admin/teams")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Teams")
@SecurityRequirement(name = "bearerAuth")
public class TeamAdminResource {

    @Inject
    ManageTeamUseCase manageTeamUseCase;

    @GET
    @RunOnVirtualThread
    @Operation(summary = "List all teams")
    @APIResponse(responseCode = "200", description = "List of teams")
    public Response listTeams() {
        List<TeamDto> teams = manageTeamUseCase.listTeams().stream()
                .map(AdminDtoMapper::toTeamDto)
                .toList();
        return Response.ok(teams).build();
    }

    @POST
    @RunOnVirtualThread
    @Operation(summary = "Create a new team")
    @APIResponse(responseCode = "201", description = "Team created")
    public Response createTeam(CreateTeamRequest request) {
        CreateTeamCommand cmd = new CreateTeamCommand(request.name(), request.displayName(), request.callCapPerHour());
        Team team = manageTeamUseCase.createTeam(cmd);
        return Response.status(Response.Status.CREATED)
                .entity(AdminDtoMapper.toTeamDto(team))
                .build();
    }

    @GET
    @Path("/{id}")
    @RunOnVirtualThread
    @Operation(summary = "Get team by ID")
    @APIResponse(responseCode = "200", description = "Team found")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response getTeam(@PathParam("id") UUID id) {
        Team team = manageTeamUseCase.getTeam(id);
        return Response.ok(AdminDtoMapper.toTeamDto(team)).build();
    }

    @PUT
    @Path("/{id}")
    @RunOnVirtualThread
    @Operation(summary = "Update a team")
    @APIResponse(responseCode = "200", description = "Team updated")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response updateTeam(@PathParam("id") UUID id, UpdateTeamRequest request) {
        UpdateTeamCommand cmd = new UpdateTeamCommand(request.displayName(), request.callCapPerHour());
        Team updated = manageTeamUseCase.updateTeam(id, cmd);
        return Response.ok(AdminDtoMapper.toTeamDto(updated)).build();
    }

    @DELETE
    @Path("/{id}")
    @RunOnVirtualThread
    @Operation(summary = "Delete a team")
    @APIResponse(responseCode = "204", description = "Team deleted")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response deleteTeam(@PathParam("id") UUID id) {
        manageTeamUseCase.deleteTeam(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/{id}/members")
    @RunOnVirtualThread
    @Operation(summary = "List members of a team")
    @APIResponse(responseCode = "200", description = "Team members")
    @APIResponse(responseCode = "404", description = "Team not found")
    @SecurityRequirement(name = "bearerAuth")
    public Response listMembers(@PathParam("id") UUID id) {
        List<TeamMemberDto> members = manageTeamUseCase.listMembers(id).stream()
                .map(AdminDtoMapper::toTeamMemberDto)
                .toList();
        return Response.ok(members).build();
    }

    @POST
    @Path("/{id}/members")
    @RunOnVirtualThread
    @Operation(summary = "Add a member to a team")
    @APIResponse(responseCode = "201", description = "Member added")
    @APIResponse(responseCode = "404", description = "Team not found")
    @SecurityRequirement(name = "bearerAuth")
    public Response addMember(@PathParam("id") UUID id, AddMemberRequest request) {
        AddMemberCommand cmd = new AddMemberCommand(request.name(), request.phone(), request.role());
        TeamMemberDto member = AdminDtoMapper.toTeamMemberDto(manageTeamUseCase.addMember(id, cmd));
        return Response.status(Response.Status.CREATED).entity(member).build();
    }

    @DELETE
    @Path("/{id}/members/{memberId}")
    @RunOnVirtualThread
    @Operation(summary = "Remove a member from a team")
    @APIResponse(responseCode = "204", description = "Member removed")
    @APIResponse(responseCode = "404", description = "Team not found")
    @SecurityRequirement(name = "bearerAuth")
    public Response removeMember(@PathParam("id") UUID id, @PathParam("memberId") UUID memberId) {
        manageTeamUseCase.removeMember(id, memberId);
        return Response.noContent().build();
    }
}
