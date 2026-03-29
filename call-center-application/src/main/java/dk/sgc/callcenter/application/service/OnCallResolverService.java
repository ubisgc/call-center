package dk.sgc.callcenter.application.service;

import dk.sgc.callcenter.application.exception.TeamNotFoundException;
import dk.sgc.callcenter.application.port.out.TeamStore;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;

import java.time.Instant;
import java.util.Optional;

public class OnCallResolverService {

    private final TeamStore teamStore;
    private final ApplicationConfig config;

    public OnCallResolverService(TeamStore teamStore, ApplicationConfig config) {
        this.teamStore = teamStore;
        this.config = config;
    }

    public Optional<OnCallEntry> resolve(String teamName, Instant at) {
        Optional<Team> team = teamStore.findByName(teamName);
        if (team.isEmpty()) {
            return tryFallbackTeam(at);
        }

        Optional<OnCallEntry> onCall = team.get().currentOnCall(at);
        if (onCall.isPresent()) {
            return onCall;
        }

        return tryFallbackTeam(at);
    }

    private Optional<OnCallEntry> tryFallbackTeam(Instant at) {
        String fallbackTeamName = config.fallbackTeamName();
        if (fallbackTeamName == null || fallbackTeamName.isBlank()) {
            return Optional.empty();
        }

        return teamStore.findByName(fallbackTeamName)
                .flatMap(fallback -> fallback.currentOnCall(at));
    }
}
