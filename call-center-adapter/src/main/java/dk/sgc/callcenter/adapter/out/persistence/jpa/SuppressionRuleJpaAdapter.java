package dk.sgc.callcenter.adapter.out.persistence.jpa;

import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.SuppressionRuleEntity;
import dk.sgc.callcenter.model.suppression.SuppressionRule;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SuppressionRuleJpaAdapter implements PanacheRepositoryBase<SuppressionRuleEntity, UUID> {

    public List<SuppressionRule> findActiveAtJpa(Instant at) {
        return find("validFrom <= ?1 and (validUntil is null or validUntil >= ?2)", at, at)
                .list()
                .stream()
                .map(EntityMapper::toSuppressionRule)
                .toList();
    }

    @Transactional
    public SuppressionRule saveRule(SuppressionRule rule) {
        SuppressionRuleEntity entity = new SuppressionRuleEntity(
                rule.id(), rule.teamName(), rule.alertNamePattern(),
                rule.stfPattern(), rule.reason(), rule.validFrom(), rule.validUntil()
        );
        persist(entity);
        return EntityMapper.toSuppressionRule(entity);
    }

    @Transactional
    public void deleteRule(UUID id) {
        deleteById(id);
    }

    public List<SuppressionRule> findAllRules() {
        return findAll().list().stream().map(EntityMapper::toSuppressionRule).toList();
    }
}
