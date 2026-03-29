package dk.sgc.callcenter.application.port.in;

import java.util.UUID;

public interface EscalateIncidentUseCase {
    void escalate(UUID incidentId);
}
