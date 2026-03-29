package dk.sgc.callcenter.bootstrap.application;

import dk.sgc.callcenter.application.command.CallInitResult;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.application.port.out.VoiceCallPort;
import dk.sgc.callcenter.application.service.AcknowledgeIncidentService;
import dk.sgc.callcenter.application.service.ApplicationConfig;
import dk.sgc.callcenter.application.service.CallOrchestrationService;
import dk.sgc.callcenter.application.service.EscalateIncidentService;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.CallOutcome;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.MemberRole;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.TeamMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CallOrchestrationServiceTest {

    private VoiceCallPort voiceCallPort;
    private IncidentStore incidentStore;
    private RetrySchedulerPort retrySchedulerPort;
    private AcknowledgeIncidentService acknowledgeIncidentService;
    private EscalateIncidentService escalateIncidentService;
    private ApplicationConfig config;

    private CallOrchestrationService service;

    @BeforeEach
    void setUp() {
        voiceCallPort = mock(VoiceCallPort.class);
        incidentStore = mock(IncidentStore.class);
        retrySchedulerPort = mock(RetrySchedulerPort.class);
        acknowledgeIncidentService = mock(AcknowledgeIncidentService.class);
        escalateIncidentService = mock(EscalateIncidentService.class);
        config = mock(ApplicationConfig.class);

        when(config.maxRetries()).thenReturn(3);
        when(config.retryIntervalSeconds()).thenReturn(180);
        when(config.callTimeoutSeconds()).thenReturn(30);
        when(config.callbackBaseUrl()).thenReturn("http://localhost:8080");

        service = new CallOrchestrationService(
                voiceCallPort,
                incidentStore,
                retrySchedulerPort,
                acknowledgeIncidentService,
                config
        );
        service.setEscalateIncidentService(escalateIncidentService);
    }

    @Test
    void initiateCallInvokesVoiceCallPortAndRecordsAttemptOnIncident() {
        Incident incident = openIncident();
        OnCallEntry onCallEntry = onCallEntry();
        when(voiceCallPort.initiateCall(any())).thenReturn(CallInitResult.success("call-sid-1"));

        service.initiateCall(incident, onCallEntry);

        verify(voiceCallPort).initiateCall(any());
        verify(incidentStore).update(incident);
        assertEquals(1, incident.attempts().size());
        assertEquals(CallOutcome.INITIATED, incident.attempts().get(0).outcome());
    }

    @Test
    void initiateCallRecordsFailedAttemptWhenVoiceCallFails() {
        Incident incident = openIncident();
        OnCallEntry onCallEntry = onCallEntry();
        when(voiceCallPort.initiateCall(any())).thenReturn(CallInitResult.failure("call failed"));

        service.initiateCall(incident, onCallEntry);

        assertEquals(1, incident.attempts().size());
        assertEquals(CallOutcome.FAILED, incident.attempts().get(0).outcome());
    }

    @Test
    void escalatesToEscalationServiceAfterMaxRetries() {
        UUID incidentId = UUID.randomUUID();
        Incident incident = incidentWithAttempts(incidentId, 3);
        when(incidentStore.findById(incidentId)).thenReturn(Optional.of(incident));

        service.handleOutcome(incidentId, incident.attempts().get(2).id(), CallOutcome.NO_ANSWER, null);

        verify(escalateIncidentService).escalate(incidentId);
    }

    @Test
    void schedulesRetryWhenBelowMaxRetries() {
        UUID incidentId = UUID.randomUUID();
        Incident incident = incidentWithAttempts(incidentId, 1);
        when(incidentStore.findById(incidentId)).thenReturn(Optional.of(incident));

        service.handleOutcome(incidentId, incident.attempts().get(0).id(), CallOutcome.NO_ANSWER, null);

        verify(retrySchedulerPort).scheduleRetry(any(), any(), any());
    }

    private Incident openIncident() {
        AlertFingerprint fp = AlertFingerprint.from("fp-HighCPU-payments");
        return new Incident(UUID.randomUUID(), fp, "payments", "HighCPU", "", "CPU is high", Instant.now());
    }

    private Incident incidentWithAttempts(UUID incidentId, int attemptCount) {
        AlertFingerprint fp = AlertFingerprint.from("fp-HighCPU-payments");
        Incident incident = new Incident(incidentId, fp, "payments", "HighCPU", "", "CPU is high", Instant.now());

        OnCallEntry entry = onCallEntry();
        when(voiceCallPort.initiateCall(any())).thenReturn(CallInitResult.success("call-sid"));

        for (int i = 0; i < attemptCount; i++) {
            service.initiateCall(incident, entry);
        }
        return incident;
    }

    private OnCallEntry onCallEntry() {
        TeamMember alice = new TeamMember(UUID.randomUUID(), "Alice", "+4512345678", MemberRole.DEVELOPER);
        return new OnCallEntry(UUID.randomUUID(), alice, Instant.EPOCH, null);
    }
}
