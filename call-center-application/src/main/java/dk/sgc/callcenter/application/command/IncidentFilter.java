package dk.sgc.callcenter.application.command;

import dk.sgc.callcenter.model.incident.IncidentStatus;

public record IncidentFilter(String team, IncidentStatus status) {}
