package dk.sgc.callcenter.application.port.out;

import java.time.Duration;
import java.util.UUID;

public interface RetrySchedulerPort {
    void scheduleRetry(UUID incidentId, UUID attemptId, Duration delay);
    void cancelRetry(UUID incidentId);
}
