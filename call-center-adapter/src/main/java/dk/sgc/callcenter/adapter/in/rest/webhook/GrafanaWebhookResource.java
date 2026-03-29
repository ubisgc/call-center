package dk.sgc.callcenter.adapter.in.rest.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import dk.sgc.callcenter.application.port.in.ProcessAlertUseCase;
import dk.sgc.callcenter.model.alert.Alert;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.logging.Logger;

@Path("/webhook/grafana")
@Tag(name = "Webhook")
@SecurityRequirement(name = "webhookSecret")
public class GrafanaWebhookResource {

    private static final Logger log = Logger.getLogger(GrafanaWebhookResource.class.getName());

    @Inject
    ProcessAlertUseCase processAlertUseCase;

    @Inject
    ObjectMapper objectMapper;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RunOnVirtualThread
    @Operation(summary = "Receive alert from Grafana/Alertmanager")
    @RequestBody(description = "Alertmanager webhook payload. Each alert must include a fingerprint field.", required = true)
    public Response receiveAlert(GrafanaPayload payload) {
        if (payload == null || payload.alerts() == null) {
            return Response.ok().build();
        }

        String rawPayload = serializePayload(payload);

        payload.alerts().forEach(grafanaAlert -> {
            Alert alert = GrafanaAlertMapper.toAlert(grafanaAlert, rawPayload);
            processAlertUseCase.process(alert);
        });

        return Response.ok().build();
    }

    private String serializePayload(GrafanaPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            log.warning("Failed to serialize grafana payload: " + e.getMessage());
            return "";
        }
    }
}
