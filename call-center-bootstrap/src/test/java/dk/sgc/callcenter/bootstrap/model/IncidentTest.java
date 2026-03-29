package dk.sgc.callcenter.bootstrap.model;

import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.Incident;
import dk.sgc.callcenter.model.incident.IncidentStatus;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentTest {

    @Test
    void acknowledgeTransitionsFromOpenToAcknowledged() {
        Incident incident = openIncident();

        incident.acknowledge("alice");

        assertEquals(IncidentStatus.ACKNOWLEDGED, incident.status());
        assertNotNull(incident.acknowledgedAt());
        assertEquals("alice", incident.acknowledgedBy());
    }

    @Test
    void acknowledgingAlreadyAcknowledgedIncidentThrowsIllegalStateException() {
        Incident incident = openIncident();
        incident.acknowledge("alice");

        assertThrows(IllegalStateException.class, () -> incident.acknowledge("bob"));
    }

    @Test
    void resolveTransitionsFromOpenToResolved() {
        Incident incident = openIncident();

        incident.resolve();

        assertEquals(IncidentStatus.RESOLVED, incident.status());
        assertNotNull(incident.resolvedAt());
    }

    @Test
    void resolveTransitionsFromAcknowledgedToResolved() {
        Incident incident = openIncident();
        incident.acknowledge("alice");

        incident.resolve();

        assertEquals(IncidentStatus.RESOLVED, incident.status());
    }

    @Test
    void resolvingAlreadyResolvedIncidentThrowsIllegalStateException() {
        Incident incident = openIncident();
        incident.resolve();

        assertThrows(IllegalStateException.class, incident::resolve);
    }

    private Incident openIncident() {
        return new Incident(
                UUID.randomUUID(),
                AlertFingerprint.from("fp-HighCPU-payments-checkout"),
                "payments",
                "HighCPU",
                "checkout",
                "CPU usage above 90%",
                Instant.now()
        );
    }
}
