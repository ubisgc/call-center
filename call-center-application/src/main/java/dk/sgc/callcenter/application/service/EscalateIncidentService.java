package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.exception.IncidentNotFoundException;
import dk.sgc.callcenter.application.port.in.EscalateIncidentUseCase;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.model.incident.CallAttempt;
import dk.sgc.callcenter.model.incident.CallOutcome;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.OnCallEntry;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

public class EscalateIncidentService implements EscalateIncidentUseCase {

    private static final Logger log = Logger.getLogger(EscalateIncidentService.class.getName());

    private final IncidentStore incidentStore;
    private final OnCallResolverService onCallResolverService;

    // Set after construction to break the circular dependency with CallOrchestrationService
    private CallOrchestrationService callOrchestrationService;

    public EscalateIncidentService(
            IncidentStore incidentStore,
            OnCallResolverService onCallResolverService
    ) {
        this.incidentStore = incidentStore;
        this.onCallResolverService = onCallResolverService;
    }

    public void setCallOrchestrationService(CallOrchestrationService callOrchestrationService) {
        this.callOrchestrationService = callOrchestrationService;
    }

    @Override
    public void escalate(UUID incidentId) {
        Incident incident = incidentStore.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        Optional<OnCallEntry> nextOnCall = onCallResolverService.resolve(incident.teamName(), Instant.now());

        if (nextOnCall.isEmpty()) {
            log.warning("Escalation failed for incident " + incidentId
                    + ": no on-call entry found for team " + incident.teamName());
            recordEscalationFailure(incident);
            return;
        }

        callOrchestrationService.initiateCall(incident, nextOnCall.get());
    }

    private void recordEscalationFailure(Incident incident) {
        CallAttempt escalationFailure = new CallAttempt(
                UUID.randomUUID(),
                incident.nextAttemptNumber(),
                "N/A",
                "N/A",
                null,
                CallOutcome.ESCALATED,
                Instant.now(),
                Instant.now(),
                0,
                null
        );
        incident.recordAttempt(escalationFailure);
        incidentStore.update(incident);
    }
}
