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
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.logging.Logger;

@Path("/webhook/alertmanager")
@Tag(name = "Webhook")
public class AlertmanagerWebhookResource {

    private static final Logger log = Logger.getLogger(AlertmanagerWebhookResource.class.getName());

    @Inject
    ProcessAlertUseCase processAlertUseCase;

    @Inject
    ObjectMapper objectMapper;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @RunOnVirtualThread
    @Operation(summary = "Receive alert from Alertmanager (no auth, in-cluster only)")
    public Response receiveAlert(String rawBody) {
        if (rawBody == null || rawBody.isBlank()) {
            return Response.ok().build();
        }

        GrafanaPayload payload;
        try {
            payload = objectMapper.readValue(rawBody, GrafanaPayload.class);
        } catch (Exception e) {
            log.warning("Failed to deserialize Alertmanager payload: " + e.getMessage());
            log.fine("Raw body: " + rawBody);
            return Response.status(400).build();
        }

        if (payload.alerts() == null) {
            return Response.ok().build();
        }

        log.info("Alertmanager webhook received: " + rawBody);

        payload.alerts().forEach(grafanaAlert -> {
            Alert alert = GrafanaAlertMapper.toAlert(grafanaAlert, rawBody);
            processAlertUseCase.process(alert);
        });

        return Response.ok().build();
    }
}
