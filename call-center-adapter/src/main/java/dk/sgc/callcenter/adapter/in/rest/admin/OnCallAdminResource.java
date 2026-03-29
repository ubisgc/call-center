package dk.sgc.callcenter.adapter.in.rest.admin;

import dk.sgc.callcenter.adapter.in.rest.admin.dto.AdminDtoMapper;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.OnCallEntryDto;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.SetOnCallRequest;
import dk.sgc.callcenter.application.port.in.ManageOnCallUseCase;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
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

@Path("/admin/teams/{teamId}/oncall")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "On-Call Schedule")
@SecurityRequirement(name = "bearerAuth")
public class OnCallAdminResource {

    @Inject
    ManageOnCallUseCase manageOnCallUseCase;

    @GET
    @RunOnVirtualThread
    @Operation(summary = "Get on-call schedule for a team")
    @APIResponse(responseCode = "200", description = "Schedule entries")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response getSchedule(@PathParam("teamId") UUID teamId) {
        List<OnCallEntryDto> schedule = manageOnCallUseCase.getSchedule(teamId).stream()
                .map(AdminDtoMapper::toOnCallEntryDto)
                .toList();
        return Response.ok(schedule).build();
    }

    @POST
    @RunOnVirtualThread
    @Operation(summary = "Add an on-call schedule entry")
    @APIResponse(responseCode = "201", description = "Entry added")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response addScheduleEntry(@PathParam("teamId") UUID teamId, SetOnCallRequest request) {
        manageOnCallUseCase.setOnCall(teamId, request.memberId(), request.validFrom(), request.validUntil());
        return Response.status(Response.Status.CREATED).build();
    }

    @DELETE
    @Path("/{entryId}")
    @RunOnVirtualThread
    @Operation(summary = "Remove an on-call schedule entry")
    @APIResponse(responseCode = "204", description = "Entry removed")
    @APIResponse(responseCode = "404", description = "Team not found")
    public Response removeScheduleEntry(@PathParam("teamId") UUID teamId, @PathParam("entryId") UUID entryId) {
        manageOnCallUseCase.removeScheduleEntry(teamId, entryId);
        return Response.noContent().build();
    }
}
