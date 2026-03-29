package dk.sgc.callcenter.bootstrap;

import dk.sgc.callcenter.application.port.in.ManageSuppressionUseCase;
import dk.sgc.callcenter.application.port.in.ProcessAlertUseCase;
import dk.sgc.callcenter.application.port.in.QueryIncidentsQuery;
import dk.sgc.callcenter.application.port.out.AlertEventStore;
import dk.sgc.callcenter.application.port.out.DedupPort;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RateLimitPort;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.application.port.out.SuppressionRuleStore;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.application.service.AcknowledgeIncidentService;
import dk.sgc.callcenter.application.service.ApplicationConfig;
import dk.sgc.callcenter.application.service.CallOrchestrationService;
import dk.sgc.callcenter.application.service.EscalateIncidentService;
import dk.sgc.callcenter.application.service.IncidentQueryService;
import dk.sgc.callcenter.application.service.OnCallResolverService;
import dk.sgc.callcenter.application.service.ProcessAlertService;
import dk.sgc.callcenter.application.service.SuppressionCheckService;
import dk.sgc.callcenter.application.service.SuppressionManagementService;
import dk.sgc.callcenter.application.service.TeamManagementService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;

@ApplicationScoped
public class ServiceConfig {

    @Inject
    AppConfig appConfig;

    @Produces
    @ApplicationScoped
    public ApplicationConfig applicationConfig() {
        return new ApplicationConfigAdapter(appConfig, appConfig.fallbackTeamName());
    }

    @Produces
    @ApplicationScoped
    public SuppressionCheckService suppressionCheckService() {
        return new SuppressionCheckService();
    }

    @Produces
    @ApplicationScoped
    public OnCallResolverService onCallResolverService(TeamStore teamStore, ApplicationConfig config) {
        return new OnCallResolverService(teamStore, config);
    }

    /**
     * Single AcknowledgeIncidentService instance, typed as the concrete class so both
     * the concrete injection point (in OrchestrationServiceHolder) and the interface
     * injection point (in IncidentAdminResource via AcknowledgeIncidentUseCase) resolve
     * to the same instance through polymorphism.
     *
     * AcknowledgeIncidentService implements AcknowledgeIncidentUseCase, so CDI can satisfy
     * both injection points with this one producer.
     */
    @Produces
    @ApplicationScoped
    public AcknowledgeIncidentService acknowledgeIncidentService(
            IncidentStore incidentStore,
            RetrySchedulerPort retrySchedulerPort
    ) {
        return new AcknowledgeIncidentService(incidentStore, retrySchedulerPort);
    }

    /**
     * Delegates to OrchestrationServiceHolder which resolves the circular dependency between
     * CallOrchestrationService and EscalateIncidentService via @PostConstruct setter wiring.
     */
    @Produces
    @ApplicationScoped
    public CallOrchestrationService callOrchestrationService(OrchestrationServiceHolder holder) {
        return holder.getCallOrchestrationService();
    }

    /**
     * EscalateIncidentService implements EscalateIncidentUseCase, so this single producer
     * satisfies both injection points.
     */
    @Produces
    @ApplicationScoped
    public EscalateIncidentService escalateIncidentService(OrchestrationServiceHolder holder) {
        return holder.getEscalateIncidentService();
    }

    @Produces
    @ApplicationScoped
    public ProcessAlertUseCase processAlertService(
            AlertEventStore alertEventStore,
            IncidentStore incidentStore,
            TeamStore teamStore,
            SuppressionRuleStore suppressionRuleStore,
            DedupPort dedupPort,
            RateLimitPort rateLimitPort,
            SuppressionCheckService suppressionCheckService,
            OnCallResolverService onCallResolverService,
            CallOrchestrationService callOrchestrationService,
            ApplicationConfig config
    ) {
        return new ProcessAlertService(
                alertEventStore,
                incidentStore,
                teamStore,
                suppressionRuleStore,
                dedupPort,
                rateLimitPort,
                suppressionCheckService,
                onCallResolverService,
                callOrchestrationService,
                config
        );
    }

    /**
     * @Dependent scope means no CDI proxy is generated — the TeamManagementService instance is
     * injected directly into each injection point. This avoids stale-proxy issues when new methods
     * are added to ManageTeamUseCase or ManageOnCallUseCase. TeamManagementService is stateless
     * (all state lives in TeamStore), so multiple instances per owning bean are safe.
     */
    @Produces
    @Dependent
    public TeamManagementService teamManagementService(TeamStore teamStore) {
        return new TeamManagementService(teamStore);
    }

    @Produces
    @ApplicationScoped
    public ManageSuppressionUseCase manageSuppressionUseCase(SuppressionRuleStore suppressionRuleStore) {
        return new SuppressionManagementService(suppressionRuleStore);
    }

    @Produces
    @ApplicationScoped
    public QueryIncidentsQuery queryIncidentsQuery(IncidentStore incidentStore) {
        return new IncidentQueryService(incidentStore);
    }
}
