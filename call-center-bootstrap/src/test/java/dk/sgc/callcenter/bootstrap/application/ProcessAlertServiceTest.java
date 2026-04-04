package dk.sgc.callcenter.bootstrap.application;

import dk.sgc.callcenter.application.port.out.AlertEventStore;
import dk.sgc.callcenter.application.port.out.DedupPort;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RateLimitPort;
import dk.sgc.callcenter.application.port.out.SuppressionRuleStore;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.application.service.ApplicationConfig;
import dk.sgc.callcenter.application.service.CallOrchestrationService;
import dk.sgc.callcenter.application.service.OnCallResolverService;
import dk.sgc.callcenter.application.service.ProcessAlertService;
import dk.sgc.callcenter.application.service.SuppressionCheckService;
import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.alert.AlertStatus;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.incident.IncidentStatus;
import dk.sgc.callcenter.model.oncall.MemberRole;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcessAlertServiceTest {

    private AlertEventStore alertEventStore;
    private IncidentStore incidentStore;
    private TeamStore teamStore;
    private SuppressionRuleStore suppressionRuleStore;
    private DedupPort dedupPort;
    private RateLimitPort rateLimitPort;
    private CallOrchestrationService callOrchestrationService;
    private OnCallResolverService onCallResolverService;
    private ApplicationConfig config;

    private ProcessAlertService processAlertService;

    @BeforeEach
    void setUp() {
        alertEventStore = mock(AlertEventStore.class);
        incidentStore = mock(IncidentStore.class);
        teamStore = mock(TeamStore.class);
        suppressionRuleStore = mock(SuppressionRuleStore.class);
        dedupPort = mock(DedupPort.class);
        rateLimitPort = mock(RateLimitPort.class);
        callOrchestrationService = mock(CallOrchestrationService.class);
        onCallResolverService = mock(OnCallResolverService.class);
        config = mock(ApplicationConfig.class);

        when(config.globalCapPerHour()).thenReturn(50);
        when(config.defaultTeamCapPerHour()).thenReturn(5);
        when(config.dedupWindowMinutes()).thenReturn(30);
        when(suppressionRuleStore.findActiveAt(any())).thenReturn(List.of());
        when(rateLimitPort.isWithinLimit(anyString(), anyInt())).thenReturn(true);
        when(rateLimitPort.isGlobalWithinLimit(anyInt())).thenReturn(true);
        when(incidentStore.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        processAlertService = new ProcessAlertService(
                alertEventStore,
                incidentStore,
                teamStore,
                suppressionRuleStore,
                dedupPort,
                rateLimitPort,
                new SuppressionCheckService(),
                onCallResolverService,
                callOrchestrationService,
                config
        );
    }

    @Test
    void dedupHitPreventsCallFromBeingInitiated() {
        Alert alert = firingAlert("HighCPU", "payments");
        when(dedupPort.isActive(alert.fingerprint())).thenReturn(true);

        processAlertService.process(alert);

        verify(callOrchestrationService, never()).initiateCall(any(), any());
        verify(incidentStore, never()).save(any());
    }

    @Test
    void happyPathSavesIncidentAndInitiatesCall() {
        Alert alert = firingAlert("HighCPU", "payments");
        OnCallEntry onCall = onCallEntry();

        when(dedupPort.isActive(alert.fingerprint())).thenReturn(false);
        when(onCallResolverService.resolve(anyString(), any())).thenReturn(Optional.of(onCall));
        when(teamStore.findByName("payments")).thenReturn(Optional.of(team()));

        processAlertService.process(alert);

        ArgumentCaptor<Incident> incidentCaptor = ArgumentCaptor.forClass(Incident.class);
        verify(incidentStore).save(incidentCaptor.capture());

        Incident savedIncident = incidentCaptor.getValue();
        assertEquals("HighCPU", savedIncident.alertName());
        assertEquals("payments", savedIncident.teamName());

        verify(callOrchestrationService).initiateCall(any(Incident.class), any(OnCallEntry.class));
        verify(dedupPort).markActive(any(AlertFingerprint.class), any(UUID.class), any());
        verify(rateLimitPort).increment("payments");
        verify(rateLimitPort).incrementGlobal();
    }

    @Test
    void resolvedAlertResolvesOpenIncident() {
        Alert alert = resolvedAlert("HighCPU", "payments");
        Incident existingIncident = openIncident(alert.fingerprint(), alert.startsAt());

        when(incidentStore.findActiveByFingerprint(alert.fingerprint()))
                .thenReturn(Optional.of(existingIncident));

        processAlertService.process(alert);

        verify(incidentStore).update(existingIncident);
        verify(callOrchestrationService, never()).initiateCall(any(), any());
    }

    @Test
    void resolvedAlertResolvesAcknowledgedIncident() {
        Alert alert = resolvedAlert("HighCPU", "payments");
        Incident existingIncident = openIncident(alert.fingerprint(), alert.startsAt());
        existingIncident.acknowledge("Alice");

        when(incidentStore.findActiveByFingerprint(alert.fingerprint()))
                .thenReturn(Optional.of(existingIncident));

        processAlertService.process(alert);

        verify(incidentStore).update(existingIncident);
        assertEquals(IncidentStatus.RESOLVED, existingIncident.status());
        verify(callOrchestrationService, never()).initiateCall(any(), any());
    }

    @Test
    void noOnCallEntryPreventsCallFromBeingInitiated() {
        Alert alert = firingAlert("HighCPU", "payments");

        when(dedupPort.isActive(alert.fingerprint())).thenReturn(false);
        when(onCallResolverService.resolve(anyString(), any())).thenReturn(Optional.empty());

        processAlertService.process(alert);

        verify(callOrchestrationService, never()).initiateCall(any(), any());
        verify(incidentStore, never()).save(any());
    }

    private Alert firingAlert(String alertName, String team) {
        AlertFingerprint fp = AlertFingerprint.from("fp-" + alertName + "-" + team);
        return new Alert(fp, alertName, team, "", "CPU high", AlertStatus.FIRING, Instant.now(), Instant.now(), "{}");
    }

    private Alert resolvedAlert(String alertName, String team) {
        AlertFingerprint fp = AlertFingerprint.from("fp-" + alertName + "-" + team);
        return new Alert(fp, alertName, team, "", "CPU high", AlertStatus.RESOLVED, Instant.now(), Instant.now(), "{}");
    }

    private OnCallEntry onCallEntry() {
        TeamMember alice = new TeamMember(UUID.randomUUID(), "Alice", "+4512345678", MemberRole.DEVELOPER);
        return new OnCallEntry(UUID.randomUUID(), alice, Instant.EPOCH, null);
    }

    private Team team() {
        return new Team(UUID.randomUUID(), "payments", "Payments", 5);
    }

    private Incident openIncident(AlertFingerprint fingerprint, Instant startsAt) {
        return new Incident(UUID.randomUUID(), fingerprint, "payments", "HighCPU", "", "desc", startsAt, Instant.now());
    }
}
