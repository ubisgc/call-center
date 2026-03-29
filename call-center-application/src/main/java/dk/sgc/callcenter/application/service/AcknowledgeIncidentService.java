package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.exception.AlreadyAcknowledgedException;
import dk.sgc.callcenter.application.exception.IncidentNotFoundException;
import dk.sgc.callcenter.application.port.in.AcknowledgeIncidentUseCase;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.application.port.out.RetrySchedulerPort;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.incident.IncidentStatus;

import java.util.UUID;

public class AcknowledgeIncidentService implements AcknowledgeIncidentUseCase {

    private final IncidentStore incidentStore;
    private final RetrySchedulerPort retrySchedulerPort;

    public AcknowledgeIncidentService(IncidentStore incidentStore, RetrySchedulerPort retrySchedulerPort) {
        this.incidentStore = incidentStore;
        this.retrySchedulerPort = retrySchedulerPort;
    }

    @Override
    public void acknowledge(UUID incidentId, String acknowledgedBy) {
        Incident incident = incidentStore.findById(incidentId)
                .orElseThrow(() -> new IncidentNotFoundException(incidentId));

        if (incident.status() == IncidentStatus.ACKNOWLEDGED) {
            throw new AlreadyAcknowledgedException(incidentId);
        }

        incident.acknowledge(acknowledgedBy);
        retrySchedulerPort.cancelRetry(incidentId);
        incidentStore.update(incident);
    }
}
