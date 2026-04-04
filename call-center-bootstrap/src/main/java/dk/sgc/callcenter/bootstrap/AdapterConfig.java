package dk.sgc.callcenter.bootstrap;

import dk.sgc.callcenter.adapter.in.rest.admin.AdminAuthFilter;
import dk.sgc.callcenter.adapter.in.rest.callback.TwilioCallbackValidator;
import dk.sgc.callcenter.adapter.in.rest.webhook.GrafanaWebhookAuthFilter;
import dk.sgc.callcenter.adapter.out.call.mock.MockVoiceCallAdapter;
import dk.sgc.callcenter.adapter.out.persistence.jpa.AlertEventJpaAdapter;
import dk.sgc.callcenter.adapter.out.persistence.jpa.IncidentJpaAdapter;
import dk.sgc.callcenter.adapter.out.persistence.jpa.SuppressionRuleJpaAdapter;
import dk.sgc.callcenter.adapter.out.persistence.jpa.TeamJpaAdapter;
import dk.sgc.callcenter.adapter.out.scheduling.inmemory.InMemoryRetrySchedulerAdapter;
import dk.sgc.callcenter.adapter.out.state.inmemory.InMemoryDedupAdapter;
import dk.sgc.callcenter.adapter.out.state.inmemory.InMemoryRateLimitAdapter;
import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.application.port.out.AlertEventStore;
import dk.sgc.callcenter.application.port.out.DedupPort;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RateLimitPort;
import java.time.Instant;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.application.port.out.SuppressionRuleStore;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.application.port.out.VoiceCallPort;
import dk.sgc.callcenter.application.service.CallOrchestrationService;
import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.CallOutcome;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.MemberRole;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import dk.sgc.callcenter.model.suppression.SuppressionRule;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

@ApplicationScoped
public class AdapterConfig {

    private static final Logger log = Logger.getLogger(AdapterConfig.class.getName());

    @Inject
    AppConfig appConfig;

    @Inject
    IncidentJpaAdapter incidentJpaAdapter;

    @Inject
    TeamJpaAdapter teamJpaAdapter;

    @Inject
    AlertEventJpaAdapter alertEventJpaAdapter;

    @Inject
    SuppressionRuleJpaAdapter suppressionRuleJpaAdapter;

    // Hold the scheduler instance so startup wiring can call setOutcomeHandler
    private final InMemoryRetrySchedulerAdapter retrySchedulerInstance = new InMemoryRetrySchedulerAdapter();

    // --- Persistence adapters ---

    @Produces
    @ApplicationScoped
    public IncidentStore incidentStore() {
        IncidentJpaAdapter jpa = incidentJpaAdapter;
        return new IncidentStore() {
            @Override
            public Optional<Incident> findActiveByFingerprint(AlertFingerprint fingerprint) {
                return jpa.findActiveByFingerprintJpa(fingerprint);
            }

            @Override
            public Optional<Incident> findByFingerprintAndStartsAt(AlertFingerprint fingerprint, Instant startsAt) {
                return jpa.findByFingerprintAndStartsAtJpa(fingerprint, startsAt);
            }

            @Override
            public Incident save(Incident incident) {
                return jpa.saveIncident(incident);
            }

            @Override
            public Optional<Incident> findById(UUID id) {
                return jpa.findByIdJpa(id);
            }

            @Override
            public PageResult<Incident> findAll(IncidentFilter filter, int page, int size) {
                return jpa.findAllJpa(filter, page, size);
            }

            @Override
            public void update(Incident incident) {
                jpa.updateIncident(incident);
            }
        };
    }

    @Produces
    @ApplicationScoped
    public TeamStore teamStore() {
        TeamJpaAdapter jpa = teamJpaAdapter;
        return new TeamStore() {
            @Override
            public Optional<Team> findByName(String name) {
                return jpa.findByNameJpa(name);
            }

            @Override
            public Optional<Team> findById(UUID id) {
                return jpa.findByIdJpa(id);
            }

            @Override
            public List<Team> findAll() {
                return jpa.findAllTeams();
            }

            @Override
            public Team save(Team team) {
                return jpa.saveTeam(team);
            }

            @Override
            public void delete(UUID id) {
                jpa.deleteTeam(id);
            }
        };
    }

    @Produces
    @ApplicationScoped
    public AlertEventStore alertEventStore() {
        AlertEventJpaAdapter jpa = alertEventJpaAdapter;
        return (Alert alert) -> jpa.saveAlert(alert);
    }

    @Produces
    @ApplicationScoped
    public SuppressionRuleStore suppressionRuleStore() {
        SuppressionRuleJpaAdapter jpa = suppressionRuleJpaAdapter;
        return new SuppressionRuleStore() {
            @Override
            public List<SuppressionRule> findActiveAt(Instant at) {
                return jpa.findActiveAtJpa(at);
            }

            @Override
            public SuppressionRule save(SuppressionRule rule) {
                return jpa.saveRule(rule);
            }

            @Override
            public void delete(UUID id) {
                jpa.deleteRule(id);
            }

            @Override
            public List<SuppressionRule> findAll() {
                return jpa.findAllRules();
            }
        };
    }

    // --- State adapters ---

    @Produces
    @ApplicationScoped
    public DedupPort dedupPort() {
        return new InMemoryDedupAdapter();
    }

    @Produces
    @ApplicationScoped
    public RateLimitPort rateLimitPort() {
        return new InMemoryRateLimitAdapter();
    }

    // --- Call adapter ---

    @Produces
    @ApplicationScoped
    public VoiceCallPort voiceCallPort() {
        return new MockVoiceCallAdapter();
    }

    // --- Scheduling adapter ---
    // Produced as RetrySchedulerPort only — the concrete instance is kept in a field
    // so onStart() can call setOutcomeHandler without CDI ambiguity.

    @Produces
    @ApplicationScoped
    public RetrySchedulerPort retrySchedulerPort() {
        return retrySchedulerInstance;
    }

    // --- Auth filters ---

    @Produces
    @ApplicationScoped
    public GrafanaWebhookAuthFilter grafanaWebhookAuthFilter() {
        return new GrafanaWebhookAuthFilter(appConfig.webhook().secret());
    }

    @Produces
    @ApplicationScoped
    public AdminAuthFilter adminAuthFilter() {
        return new AdminAuthFilter(appConfig.admin().apiKey());
    }

    @Produces
    @ApplicationScoped
    public TwilioCallbackValidator twilioCallbackValidator() {
        return new TwilioCallbackValidator();
    }

    // --- Startup wiring and optional dev seed data ---

    void onStart(
            @Observes StartupEvent event,
            CallOrchestrationService callOrchestrationService,
            TeamStore teamStore
    ) {
        wireRetrySchedulerOutcomeHandler(callOrchestrationService);

        if (appConfig.seedEnabled()) {
            seedDevData(teamStore);
        }
    }

    private void wireRetrySchedulerOutcomeHandler(CallOrchestrationService callOrchestrationService) {
        retrySchedulerInstance.setOutcomeHandler(
                (incidentId, attemptId) ->
                        callOrchestrationService.handleOutcome(incidentId, attemptId, CallOutcome.NO_ANSWER, null)
        );
        log.info("Retry scheduler outcome handler wired to CallOrchestrationService");
    }

    private void seedDevData(TeamStore teamStore) {
        log.info("Seeding dev data: creating 'payments' team with on-call entry");
        Team paymentsTeam = new Team(UUID.randomUUID(), "payments", "Payments Team", 5);
        TeamMember alice = new TeamMember(UUID.randomUUID(), "Alice", "+4512345678", MemberRole.DEVELOPER);
        paymentsTeam.addMember(alice);
        OnCallEntry devOnCall = new OnCallEntry(UUID.randomUUID(), alice, Instant.EPOCH, null);
        paymentsTeam.addScheduleEntry(devOnCall);
        teamStore.save(paymentsTeam);
    }
}
