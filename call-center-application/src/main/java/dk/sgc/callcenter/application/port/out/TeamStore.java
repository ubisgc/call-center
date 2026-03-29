package dk.sgc.callcenter.application.port.out;

import dk.sgc.callcenter.model.oncall.Team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamStore {
    Optional<Team> findByName(String name);
    Optional<Team> findById(UUID id);
    List<Team> findAll();
    Team save(Team team);
    void delete(UUID id);
}
