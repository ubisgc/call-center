package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.command.CallInitResult;
import dk.sgc.callcenter.application.command.CallRequest;
import dk.sgc.callcenter.application.exception.IncidentNotFoundException;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.application.port.out.VoiceCallPort;
import dk.sgc.callcenter.model.incident.CallAttempt;
import dk.sgc.callcenter.model.incident.CallOutcome;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.OnCallEntry;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

public class CallOrchestrationService implements dk.sgc.callcenter.application.port.in.HandleCallOutcomeUseCase {

    private final VoiceCallPort voiceCallPort;
    private final IncidentStore incidentStore;
    private final RetrySchedulerPort retrySchedulerPort;
    private final AcknowledgeIncidentService acknowledgeIncidentService;
    private final ApplicationConfig config;

    // Set after construction to break circular dependency: EscalateIncidentService → CallOrchestrationService → EscalateIncidentService
    private EscalateIncidentService escalateIncidentService;

    public CallOrchestrationService(
            VoiceCallPort voiceCallPort,
            IncidentStore incidentStore,
            RetrySchedulerPort retrySchedulerPort,
            AcknowledgeIncidentService acknowledgeIncidentService,
            ApplicationConfig config
    ) {
        this.voiceCallPort = voiceCallPort;
        this.incidentStore = incidentStore;
        this.retrySchedulerPort = retrySchedulerPort;
        this.acknowledgeIncidentService = acknowledgeIncidentService;
        this.config = config;
    }

    public void setEscalateIncidentService(EscalateIncidentService escalateIncidentService) {
        this.escalateIncidentService = escalateIncidentService;
    }

    public void initiateCall(Incident incident, OnCallEntry onCallEntry) {
        CallRequest request = buildCallRequest(incident, onCallEntry);
        CallInitResult result = voiceCallPort.initiateCall(request);

        UUID attemptId = UUID.randomUUID();
        CallAttempt attempt = new CallAttempt(
                attemptId,
                incident.nextAttemptNumber(),
                onCallEntry.member().phone(),
                onCallEntry.member().name(),
                result.success() ? result.providerCallId() : null,
                result.success() ? CallOutcome.INITIATED : CallOutcome.FAILED,
                Instant.now(),
                null,
                null,
                null
        );

        incident.recordAttempt(attempt);
        incidentStore.update(incident);
    }

    public void handleOutcome(UUID incidentId, UUID attemptId, CallOutcome outcome, String dtmf) {
        Incident incident = incidentStore.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        updateAttemptOutcome(incident, attemptId, outcome, dtmf);

        switch (outcome) {
            case ACKNOWLEDGED -> acknowledgeIncidentService.acknowledge(incidentId, resolveAttemptPhone(incident, attemptId));
            case NO_ANSWER, FAILED, BUSY -> handleUnsuccessfulCall(incident);
            default -> incidentStore.update(incident);
        }
    }

    private void handleUnsuccessfulCall(Incident incident) {
        int attemptCount = incident.attempts().size();
        if (attemptCount < config.maxRetries()) {
            Duration retryDelay = Duration.ofSeconds(config.retryIntervalSeconds());
            UUID lastAttemptId = incident.attempts().get(attemptCount - 1).id();
            retrySchedulerPort.scheduleRetry(incident.id(), lastAttemptId, retryDelay);
        } else {
            escalateIncidentService.escalate(incident.id());
        }
        incidentStore.update(incident);
    }

    private void updateAttemptOutcome(Incident incident, UUID attemptId, CallOutcome outcome, String dtmf) {
        incident.attempts().stream()
                .filter(a -> a.id().equals(attemptId))
                .findFirst()
                .ifPresent(existing -> {
                    CallAttempt updated = new CallAttempt(
                            existing.id(),
                            existing.attemptNumber(),
                            existing.targetPhone(),
                            existing.targetName(),
                            existing.providerCallId(),
                            outcome,
                            existing.initiatedAt(),
                            Instant.now(),
                            null,
                            dtmf
                    );
                    incident.updateAttempt(updated);
                });
    }

    private String resolveAttemptPhone(Incident incident, UUID attemptId) {
        return incident.attempts().stream()
                .filter(a -> a.id().equals(attemptId))
                .map(CallAttempt::targetPhone)
                .findFirst()
                .orElse("unknown");
    }

    private CallRequest buildCallRequest(Incident incident, OnCallEntry onCallEntry) {
        String message = buildAlertMessage(incident);
        String callbackUrl = config.callbackBaseUrl()
                + "/callback/twilio?incident=" + incident.id()
                + "&attempt={attemptId}";

        return new CallRequest(
                onCallEntry.member().phone(),
                onCallEntry.member().name(),
                message,
                callbackUrl,
                config.callTimeoutSeconds()
        );
    }

    private String buildAlertMessage(Incident incident) {
        return "Alert: " + incident.alertName()
                + " for team " + incident.teamName()
                + ". " + incident.description()
                + ". Press 1 to acknowledge.";
    }
}
