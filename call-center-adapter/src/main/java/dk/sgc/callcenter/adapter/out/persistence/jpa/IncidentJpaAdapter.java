package dk.sgc.callcenter.adapter.out.persistence.jpa;

import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.CallAttemptEntity;
import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.IncidentEntity;
import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.incident.Incident;
import java.time.Instant;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class IncidentJpaAdapter implements PanacheRepositoryBase<IncidentEntity, UUID> {

    @Transactional
    public Incident saveIncident(Incident incident) {
        IncidentEntity entity = EntityMapper.fromIncident(incident);
        persist(entity);
        incident.attempts().forEach(a -> {
            CallAttemptEntity ca = EntityMapper.fromCallAttempt(a, entity);
            getEntityManager().persist(ca);
        });
        return EntityMapper.toIncident(getEntityManager().merge(entity));
    }

    @Transactional
    public void updateIncident(Incident incident) {
        IncidentEntity entity = findById(incident.id());
        if (entity == null) return;
        entity.setStatus(incident.status().name());
        entity.setAcknowledgedAt(incident.acknowledgedAt());
        entity.setAcknowledgedBy(incident.acknowledgedBy());
        entity.setResolvedAt(incident.resolvedAt());
        Map<UUID, CallAttemptEntity> existing = entity.getAttempts().stream()
                .collect(Collectors.toMap(CallAttemptEntity::getId, ca -> ca));
        incident.attempts().forEach(a -> {
            CallAttemptEntity ca = existing.get(a.id());
            if (ca != null) {
                ca.setOutcome(a.outcome().name());
                ca.setEndedAt(a.endedAt());
                ca.setDurationSeconds(a.durationSeconds());
                ca.setDtmfResponse(a.dtmfResponse());
            } else {
                entity.getAttempts().add(EntityMapper.fromCallAttempt(a, entity));
            }
        });
    }

    public Optional<Incident> findActiveByFingerprintJpa(AlertFingerprint fingerprint) {
        return find("fingerprint = ?1 and status != 'RESOLVED'", fingerprint.value())
                .firstResultOptional()
                .map(EntityMapper::toIncident);
    }

    public Optional<Incident> findByFingerprintAndStartsAtJpa(AlertFingerprint fingerprint, Instant startsAt) {
        return find("fingerprint = ?1 and startedAt = ?2", fingerprint.value(), startsAt)
                .firstResultOptional()
                .map(EntityMapper::toIncident);
    }

    public Optional<Incident> findByIdJpa(UUID id) {
        return Optional.ofNullable(findById(id)).map(EntityMapper::toIncident);
    }

    public PageResult<Incident> findAllJpa(IncidentFilter filter, int page, int size) {
        PanacheQuery<IncidentEntity> query = buildFilterQuery(filter);
        long total = query.count();
        List<Incident> content = query.page(page, size).list()
                .stream().map(EntityMapper::toIncident).toList();
        return new PageResult<>(content, page, size, total);
    }

    private PanacheQuery<IncidentEntity> buildFilterQuery(IncidentFilter filter) {
        if (filter.team() != null && filter.status() != null) {
            return find("teamName = ?1 and status = ?2", filter.team(), filter.status().name());
        }
        if (filter.team() != null) {
            return find("teamName", filter.team());
        }
        if (filter.status() != null) {
            return find("status", filter.status().name());
        }
        return findAll();
    }
}
