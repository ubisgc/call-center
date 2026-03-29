package dk.sgc.callcenter.application.exception;

import java.util.UUID;

public class AlreadyAcknowledgedException extends RuntimeException {

    public AlreadyAcknowledgedException(UUID incidentId) {
        super("Incident " + incidentId + " has already been acknowledged.");
    }
}
