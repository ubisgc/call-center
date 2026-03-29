package dk.sgc.callcenter.application.port.in;

import dk.sgc.callcenter.application.command.IncidentFilter;
import dk.sgc.callcenter.application.command.PageResult;
import dk.sgc.callcenter.model.incident.Incident;

import java.util.UUID;

public interface QueryIncidentsQuery {
    PageResult<Incident> list(IncidentFilter filter, int page, int size);
    Incident getById(UUID id);
}
