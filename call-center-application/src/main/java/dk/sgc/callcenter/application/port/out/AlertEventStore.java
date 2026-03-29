package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.model.alert.Alert;

public interface AlertEventStore {
    void save(Alert alert);
}
