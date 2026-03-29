package dk.sgc.callcenter.adapter.in.rest.admin;

import dk.sgc.callcenter.adapter.in.rest.admin.dto.AdminDtoMapper;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.CreateSuppressionRequest;
import dk.sgc.callcenter.adapter.in.rest.admin.dto.SuppressionRuleDto;
import dk.sgc.callcenter.application.command.CreateSuppressionCommand;
import dk.sgc.callcenter.application.port.in.ManageSuppressionUseCase;
import dk.sgc.callcenter.model.suppression.SuppressionRule;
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

@Path("/admin/suppressions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Suppressions")
@SecurityRequirement(name = "bearerAuth")
public class SuppressionAdminResource {

    @Inject
    ManageSuppressionUseCase manageSuppressionUseCase;

    @GET
    @RunOnVirtualThread
    @Operation(summary = "List all suppression rules")
    @APIResponse(responseCode = "200", description = "List of suppression rules")
    public Response listRules() {
        List<SuppressionRuleDto> rules = manageSuppressionUseCase.listRules().stream()
                .map(AdminDtoMapper::toSuppressionRuleDto)
                .toList();
        return Response.ok(rules).build();
    }

    @POST
    @RunOnVirtualThread
    @Operation(summary = "Create a suppression rule")
    @APIResponse(responseCode = "201", description = "Suppression rule created")
    public Response createRule(CreateSuppressionRequest request) {
        CreateSuppressionCommand cmd = new CreateSuppressionCommand(
                request.teamName(),
                request.alertNamePattern(),
                request.stfPattern(),
                request.reason(),
                request.validFrom(),
                request.validUntil()
        );
        SuppressionRule rule = manageSuppressionUseCase.createRule(cmd);
        return Response.status(Response.Status.CREATED)
                .entity(AdminDtoMapper.toSuppressionRuleDto(rule))
                .build();
    }

    @DELETE
    @Path("/{id}")
    @RunOnVirtualThread
    @Operation(summary = "Delete a suppression rule")
    @APIResponse(responseCode = "204", description = "Suppression rule deleted")
    public Response deleteRule(@PathParam("id") UUID id) {
        manageSuppressionUseCase.deleteRule(id);
        return Response.noContent().build();
    }
}
