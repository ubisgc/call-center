package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.model.alert.Alert;

public interface ProcessAlertUseCase {
    void process(Alert alert);
}
