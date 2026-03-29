package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface SuppressionRuleStore {
    List<SuppressionRule> findActiveAt(Instant at);
    SuppressionRule save(SuppressionRule rule);
    void delete(UUID id);
    List<SuppressionRule> findAll();
}
