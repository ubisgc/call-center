package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.port.in.ProcessAlertUseCase;
import dk.sgc.callcenter.application.port.out.AlertEventStore;
import dk.sgc.callcenter.application.port.out.DedupPort;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RateLimitPort;
import dk.sgc.callcenter.application.port.out.SuppressionRuleStore;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.alert.AlertStatus;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

public class ProcessAlertService implements ProcessAlertUseCase {

    private static final Logger log = Logger.getLogger(ProcessAlertService.class.getName());

    private final AlertEventStore alertEventStore;
    private final IncidentStore incidentStore;
    private final TeamStore teamStore;
    private final SuppressionRuleStore suppressionRuleStore;
    private final DedupPort dedupPort;
    private final RateLimitPort rateLimitPort;
    private final SuppressionCheckService suppressionCheckService;
    private final OnCallResolverService onCallResolverService;
    private final CallOrchestrationService callOrchestrationService;
    private final ApplicationConfig config;

    public ProcessAlertService(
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
        this.alertEventStore = alertEventStore;
        this.incidentStore = incidentStore;
        this.teamStore = teamStore;
        this.suppressionRuleStore = suppressionRuleStore;
        this.dedupPort = dedupPort;
        this.rateLimitPort = rateLimitPort;
        this.suppressionCheckService = suppressionCheckService;
        this.onCallResolverService = onCallResolverService;
        this.callOrchestrationService = callOrchestrationService;
        this.config = config;
    }

    @Override
    public void process(Alert alert) {
        alertEventStore.save(alert);

        if (alert.status() == AlertStatus.RESOLVED) {
            handleResolvedAlert(alert);
            return;
        }

        AlertFingerprint fingerprint = alert.fingerprint();

        if (dedupPort.isActive(fingerprint)) {
            log.fine("Alert deduplicated: " + alert.alertName() + " for team " + alert.team());
            return;
        }

        Instant now = Instant.now();
        List<SuppressionRule> activeRules = suppressionRuleStore.findActiveAt(now);
        if (suppressionCheckService.isSuppressed(alert, now, activeRules)) {
            log.info("Alert suppressed: " + alert.alertName() + " for team " + alert.team());
            return;
        }

        int teamCap = resolveTeamCap(alert.team());
        if (!rateLimitPort.isWithinLimit(alert.team(), teamCap)) {
            log.warning("Team rate limit exceeded for team: " + alert.team());
            return;
        }
        if (!rateLimitPort.isGlobalWithinLimit(config.globalCapPerHour())) {
            log.warning("Global rate limit exceeded");
            return;
        }

        Optional<OnCallEntry> onCallEntry = onCallResolverService.resolve(alert.team(), now);
        if (onCallEntry.isEmpty()) {
            log.warning("No on-call entry found for team: " + alert.team());
            return;
        }

        Incident incident = createIncident(alert, fingerprint);
        incidentStore.save(incident);

        Duration dedupWindow = Duration.ofMinutes(config.dedupWindowMinutes());
        dedupPort.markActive(fingerprint, incident.id(), dedupWindow);

        rateLimitPort.increment(alert.team());
        rateLimitPort.incrementGlobal();

        callOrchestrationService.initiateCall(incident, onCallEntry.get());
    }

    private void handleResolvedAlert(Alert alert) {
        incidentStore.findActiveByFingerprint(alert.fingerprint()).ifPresent(incident -> {
            incident.resolve();
            incidentStore.update(incident);
        });
        dedupPort.clear(alert.fingerprint());
    }

    private Incident createIncident(Alert alert, AlertFingerprint fingerprint) {
        return new Incident(
                UUID.randomUUID(),
                fingerprint,
                alert.team(),
                alert.alertName(),
                alert.stf(),
                alert.description(),
                alert.startsAt(),
                Instant.now()
        );
    }

    private int resolveTeamCap(String teamName) {
        return teamStore.findByName(teamName)
                .map(Team::callCapPerHour)
                .orElse(config.defaultTeamCapPerHour());
    }
}
