package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.command.CreateSuppressionCommand;
import dk.sgc.callcenter.application.port.in.ManageSuppressionUseCase;
import dk.sgc.callcenter.application.port.out.SuppressionRuleStore;
import dk.sgc.callcenter.model.suppression.SuppressionRule;

import java.util.List;
import java.util.UUID;

public class SuppressionManagementService implements ManageSuppressionUseCase {

    private final SuppressionRuleStore suppressionRuleStore;

    public SuppressionManagementService(SuppressionRuleStore suppressionRuleStore) {
        this.suppressionRuleStore = suppressionRuleStore;
    }

    @Override
    public SuppressionRule createRule(CreateSuppressionCommand cmd) {
        SuppressionRule rule = new SuppressionRule(
                UUID.randomUUID(),
                cmd.teamName(),
                cmd.alertNamePattern(),
                cmd.stfPattern(),
                cmd.reason(),
                cmd.validFrom(),
                cmd.validUntil()
        );
        return suppressionRuleStore.save(rule);
    }

    @Override
    public void deleteRule(UUID id) {
        suppressionRuleStore.delete(id);
    }

    @Override
    public List<SuppressionRule> listRules() {
        return suppressionRuleStore.findAll();
    }
}
