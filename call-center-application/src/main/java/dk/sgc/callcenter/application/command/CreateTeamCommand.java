package dk.sgc.callcenter.application.command;

public record CreateTeamCommand(String name, String displayName, int callCapPerHour) {}
