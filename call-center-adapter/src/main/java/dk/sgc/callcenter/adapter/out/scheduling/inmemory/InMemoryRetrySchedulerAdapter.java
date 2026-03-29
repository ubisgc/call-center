package dk.sgc.callcenter.adapter.out.scheduling.inmemory;

import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.model.incident.CallOutcome;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.logging.Logger;

/**
 * In-memory retry scheduler using a ScheduledExecutorService.
 *
 * The outcomeHandler callback is injected after construction to avoid a circular
 * dependency: CallOrchestrationService → RetrySchedulerPort → CallOrchestrationService.
 * The bootstrap module calls setOutcomeHandler once both are constructed.
 */
public class InMemoryRetrySchedulerAdapter implements RetrySchedulerPort {

    private static final Logger log = Logger.getLogger(InMemoryRetrySchedulerAdapter.class.getName());

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(
            r -> Thread.ofVirtual().name("retry-scheduler").unstarted(r)
    );

    private final Map<UUID, ScheduledFuture<?>> pendingRetries = new ConcurrentHashMap<>();

    // BiConsumer<incidentId, attemptId> — set after construction
    private BiConsumer<UUID, UUID> outcomeHandler;

    public void setOutcomeHandler(BiConsumer<UUID, UUID> outcomeHandler) {
        this.outcomeHandler = outcomeHandler;
    }

    @Override
    public void scheduleRetry(UUID incidentId, UUID attemptId, Duration delay) {
        cancelRetry(incidentId);

        ScheduledFuture<?> future = scheduler.schedule(
                () -> executeRetry(incidentId, attemptId),
                delay.toSeconds(),
                TimeUnit.SECONDS
        );

        pendingRetries.put(incidentId, future);
        log.info("Scheduled retry for incident " + incidentId + " in " + delay.toSeconds() + "s");
    }

    @Override
    public void cancelRetry(UUID incidentId) {
        ScheduledFuture<?> future = pendingRetries.remove(incidentId);
        if (future != null) {
            future.cancel(false);
            log.info("Cancelled retry for incident " + incidentId);
        }
    }

    private void executeRetry(UUID incidentId, UUID attemptId) {
        if (outcomeHandler == null) {
            log.warning("Retry handler not configured — skipping retry for incident " + incidentId);
            return;
        }
        try {
            log.info("Executing retry for incident " + incidentId);
            outcomeHandler.accept(incidentId, attemptId);
        } catch (Exception e) {
            log.warning("Retry execution failed for incident " + incidentId + ": " + e.getMessage());
        }
    }
}
