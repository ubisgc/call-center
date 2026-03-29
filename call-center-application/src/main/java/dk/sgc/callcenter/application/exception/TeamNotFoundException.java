package dk.sgc.callcenter.application.exception;

import java.util.UUID;

public class TeamNotFoundException extends RuntimeException {

    public TeamNotFoundException(UUID id) {
        super("Team not found with id: " + id);
    }

    public TeamNotFoundException(String name) {
        super("Team not found with name: " + name);
    }
}
