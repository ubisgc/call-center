package dk.sgc.callcenter.adapter.in.rest.callback;

import dk.sgc.callcenter.application.port.in.HandleCallOutcomeUseCase;
import dk.sgc.callcenter.model.incident.CallOutcome;
import io.smallrye.common.annotation.RunOnVirtualThread;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.UUID;
import java.util.logging.Logger;

@Path("/callback/twilio")
@Tag(name = "Callback")
public class TwilioCallbackResource {

    private static final Logger log = Logger.getLogger(TwilioCallbackResource.class.getName());

    @Inject
    HandleCallOutcomeUseCase handleCallOutcomeUseCase;

    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_XML)
    @RunOnVirtualThread
    public Response handleTwilioCallback(
            @QueryParam("incident") UUID incidentId,
            @QueryParam("attempt") UUID attemptId,
            @FormParam("CallStatus") String callStatus,
            @FormParam("Digits") String digits
    ) {
        log.warning("v0.1: Twilio signature validation is skipped");

        if (incidentId == null || attemptId == null) {
            log.warning("Twilio callback received with missing incidentId or attemptId");
            return Response.ok("<Response/>").build();
        }

        CallOutcome outcome = resolveOutcome(callStatus, digits);
        handleCallOutcomeUseCase.handleOutcome(incidentId, attemptId, outcome, digits);

        return Response.ok("<Response/>").build();
    }

    private CallOutcome resolveOutcome(String callStatus, String digits) {
        if ("1".equals(digits)) {
            return CallOutcome.ACKNOWLEDGED;
        }

        if (callStatus == null) {
            return CallOutcome.FAILED;
        }

        return switch (callStatus.toLowerCase()) {
            case "completed" -> CallOutcome.ANSWERED;
            case "no-answer" -> CallOutcome.NO_ANSWER;
            case "busy" -> CallOutcome.BUSY;
            case "failed", "canceled" -> CallOutcome.FAILED;
            default -> CallOutcome.ANSWERED;
        };
    }
}
