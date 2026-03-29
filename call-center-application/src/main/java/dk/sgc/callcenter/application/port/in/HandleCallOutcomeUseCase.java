package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.model.incident.CallOutcome;

import java.util.UUID;

public interface HandleCallOutcomeUseCase {
    void handleOutcome(UUID incidentId, UUID attemptId, CallOutcome outcome, String dtmfResponse);
}
