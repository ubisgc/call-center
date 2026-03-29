package dk.sgc.callcenter.adapter.out.persistence.jpa;

import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.AlertEventEntity;
import dk.sgc.callcenter.model.alert.Alert;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.util.UUID;

@ApplicationScoped
public class AlertEventJpaAdapter implements PanacheRepositoryBase<AlertEventEntity, UUID> {

    @Transactional
    public void saveAlert(Alert alert) {
        AlertEventEntity entity = new AlertEventEntity(
                UUID.randomUUID(),
                alert.fingerprint().value(),
                alert.alertName(),
                alert.team(),
                alert.stf(),
                alert.description(),
                alert.status().name(),
                alert.rawPayload(),
                alert.receivedAt()
        );
        persist(entity);
    }
}
