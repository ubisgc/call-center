package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.application.command.CreateSuppressionCommand;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.util.List;
import java.util.UUID;

public interface ManageSuppressionUseCase {
    SuppressionRule createRule(CreateSuppressionCommand cmd);
    void deleteRule(UUID id);
    List<SuppressionRule> listRules();
}
