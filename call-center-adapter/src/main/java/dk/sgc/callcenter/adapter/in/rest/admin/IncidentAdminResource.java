package dk.sgc.callcenter.adapter.in.rest.admin;

import dk.sgc.callcenter.adapter.in.rest.admin.dto.AcknowledgeRequest;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.AdminDtoMapper;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.IncidentDto;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.IncidentPageDto;
import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.application.port.in.AcknowledgeIncidentUseCase;
import dk.sgc.callcenter.application.port.in.QueryIncidentsQuery;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.incident.IncidentStatus;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@Path("/admin/incidents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Incidents")
@SecurityRequirement(name = "bearerAuth")
public class IncidentAdminResource {

    @Inject
    QueryIncidentsQuery queryIncidentsQuery;

    @Inject
    AcknowledgeIncidentUseCase acknowledgeIncidentUseCase;

    @GET
    @RunOnVirtualThread
    @Operation(summary = "List incidents with optional filtering")
    @APIResponse(responseCode = "200", description = "Paginated list of incidents")
    public Response listIncidents(
            @Parameter(description = "Filter by team name") @QueryParam("team") String team,
            @Parameter(description = "Filter by status", schema = @Schema(enumeration = {"OPEN", "ACKNOWLEDGED", "RESOLVED"})) @QueryParam("status") IncidentStatus status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("20") int size
    ) {
        IncidentFilter filter = new IncidentFilter(team, status);
        PageResult<Incident> result = queryIncidentsQuery.list(filter, page, size);

        List<IncidentDto> dtos = result.content().stream()
                .map(AdminDtoMapper::toIncidentDto)
                .toList();

        int totalPages = (int) Math.ceil((double) result.totalElements() / result.size());
        IncidentPageDto pageDto = new IncidentPageDto(dtos, result.page(), result.size(), result.totalElements(), totalPages);

        return Response.ok(pageDto).build();
    }

    @GET
    @Path("/{id}")
    @RunOnVirtualThread
    @Operation(summary = "Get incident by ID")
    @APIResponse(responseCode = "200", description = "Incident found")
    @APIResponse(responseCode = "404", description = "Incident not found")
    public Response getIncident(@PathParam("id") UUID id) {
        Incident incident = queryIncidentsQuery.getById(id);
        return Response.ok(AdminDtoMapper.toIncidentDto(incident)).build();
    }

    @POST
    @Path("/{id}/acknowledge")
    @RunOnVirtualThread
    @Operation(summary = "Acknowledge an incident")
    @APIResponse(responseCode = "200", description = "Incident acknowledged")
    @APIResponse(responseCode = "404", description = "Incident not found")
    @APIResponse(responseCode = "409", description = "Incident already acknowledged")
    public Response acknowledgeIncident(@PathParam("id") UUID id, AcknowledgeRequest request) {
        acknowledgeIncidentUseCase.acknowledge(id, request.acknowledgedBy());
        return Response.ok().build();
    }
}
