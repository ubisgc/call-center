package dk.sgc.callcenter.application.port.in;

import java.util.UUID;

public interface AcknowledgeIncidentUseCase {
    void acknowledge(UUID incidentId, String acknowledgedBy);
}
