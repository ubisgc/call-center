package dk.sgc.callcenter.application.exception;

import java.util.UUID;

public class IncidentNotFoundException extends RuntimeException {

    public IncidentNotFoundException(UUID id) {
        super("Incident not found with id: " + id);
    }
}
