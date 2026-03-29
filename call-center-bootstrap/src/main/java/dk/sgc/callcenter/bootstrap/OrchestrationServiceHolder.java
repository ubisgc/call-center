package dk.sgc.callcenter.bootstrap;

import dk.sgc.callcenter.application.service.AcknowledgeIncidentService;
import dk.sgc.callcenter.application.service.ApplicationConfig;
import dk.sgc.callcenter.application.service.CallOrchestrationService;
import dk.sgc.callcenter.application.service.EscalateIncidentService;
import dk.sgc.callcenter.application.service.OnCallResolverService;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.application.port.out.VoiceCallPort;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Resolves the circular dependency between CallOrchestrationService and EscalateIncidentService
 * by constructing both in a single @PostConstruct and wiring them via setters.
 *
 * CallOrchestrationService → EscalateIncidentService → CallOrchestrationService
 */
@ApplicationScoped
public class OrchestrationServiceHolder {

    @Inject
    VoiceCallPort voiceCallPort;

    @Inject
    IncidentStore incidentStore;

    @Inject
    RetrySchedulerPort retrySchedulerPort;

    @Inject
    AcknowledgeIncidentService acknowledgeIncidentService;

    @Inject
    OnCallResolverService onCallResolverService;

    @Inject
    ApplicationConfig applicationConfig;

    private CallOrchestrationService callOrchestrationService;
    private EscalateIncidentService escalateIncidentService;

    @PostConstruct
    void wire() {
        escalateIncidentService = new EscalateIncidentService(incidentStore, onCallResolverService);

        callOrchestrationService = new CallOrchestrationService(
                voiceCallPort,
                incidentStore,
                retrySchedulerPort,
                acknowledgeIncidentService,
                applicationConfig
        );

        escalateIncidentService.setCallOrchestrationService(callOrchestrationService);
        callOrchestrationService.setEscalateIncidentService(escalateIncidentService);
    }

    public CallOrchestrationService getCallOrchestrationService() {
        return callOrchestrationService;
    }

    public EscalateIncidentService getEscalateIncidentService() {
        return escalateIncidentService;
    }
}
