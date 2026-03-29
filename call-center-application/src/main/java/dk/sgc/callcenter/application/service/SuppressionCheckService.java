package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.time.Instant;
import java.util.List;

public class SuppressionCheckService {

    public boolean isSuppressed(Alert alert, Instant at, List<SuppressionRule> rules) {
        return rules.stream().anyMatch(rule -> rule.matches(alert, at));
    }
}
