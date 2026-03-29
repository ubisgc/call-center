package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.application.exception.IncidentNotFoundException;
import dk.sgc.callcenter.application.port.in.QueryIncidentsQuery;
import dk.sgc.callcenter.application.port.out.IncidentStore;
import dk.sgc.callcenter.model.incident.Incident;

import java.util.UUID;

public class IncidentQueryService implements QueryIncidentsQuery {

    private final IncidentStore incidentStore;

    public IncidentQueryService(IncidentStore incidentStore) {
        this.incidentStore = incidentStore;
    }

    @Override
    public PageResult<Incident> list(IncidentFilter filter, int page, int size) {
        return incidentStore.findAll(filter, page, size);
    }

    @Override
    public Incident getById(UUID id) {
        return incidentStore.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(id));
    }
}
