package dk.sgc.callcenter.adapter.out.persistence.jpa;

import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.OnCallEntryEntity;
import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.TeamEntity;
import dk.sgc.callcenter.adapter.out.persistence.jpa.entity.TeamMemberEntity;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@ApplicationScoped
public class TeamJpaAdapter implements PanacheRepositoryBase<TeamEntity, UUID> {

    @Transactional
    public Team saveTeam(Team team) {
        TeamEntity entity = findById(team.id());
        if (entity == null) {
            entity = new TeamEntity(team.id(), team.name(), team.displayName(), team.callCapPerHour());
            persist(entity);
            for (TeamMember m : team.getMembers()) {
                entity.getMembers().add(new TeamMemberEntity(m.id(), entity, m.name(), m.phone(), m.role().name()));
            }
        } else {
            entity.setDisplayName(team.displayName());
            entity.setCallCapPerHour(team.callCapPerHour());
            entity.setUpdatedAt(Instant.now());

            Set<UUID> existingMemberIds = entity.getMembers().stream()
                    .map(TeamMemberEntity::getId).collect(Collectors.toSet());
            Set<UUID> incomingMemberIds = team.getMembers().stream()
                    .map(TeamMember::id).collect(Collectors.toSet());
            entity.getMembers().removeIf(me -> !incomingMemberIds.contains(me.getId()));
            for (TeamMember m : team.getMembers()) {
                if (!existingMemberIds.contains(m.id())) {
                    entity.getMembers().add(new TeamMemberEntity(m.id(), entity, m.name(), m.phone(), m.role().name()));
                }
            }

            Set<UUID> existingEntryIds = entity.getOnCallEntries().stream()
                    .map(OnCallEntryEntity::getId).collect(Collectors.toSet());
            Set<UUID> incomingEntryIds = team.scheduleEntries().stream()
                    .map(OnCallEntry::id).collect(Collectors.toSet());
            entity.getOnCallEntries().removeIf(oe -> !incomingEntryIds.contains(oe.getId()));
        }

        // Resolve member entities from the in-memory collection (avoids find() before flush)
        Map<UUID, TeamMemberEntity> memberIndex = entity.getMembers().stream()
                .collect(Collectors.toMap(TeamMemberEntity::getId, me -> me));

        Set<UUID> persistedEntryIds = entity.getOnCallEntries().stream()
                .map(OnCallEntryEntity::getId).collect(Collectors.toSet());
        for (OnCallEntry e : team.scheduleEntries()) {
            if (!persistedEntryIds.contains(e.id())) {
                TeamMemberEntity memberEntity = memberIndex.get(e.member().id());
                entity.getOnCallEntries().add(new OnCallEntryEntity(e.id(), entity, memberEntity, e.validFrom(), e.validUntil()));
            }
        }
        return EntityMapper.toTeam(entity);
    }

    @Transactional
    public void deleteTeam(UUID id) {
        deleteById(id);
    }

    public Optional<Team> findByNameJpa(String name) {
        return find("name", name).firstResultOptional().map(EntityMapper::toTeam);
    }

    public Optional<Team> findByIdJpa(UUID id) {
        return Optional.ofNullable(findById(id)).map(EntityMapper::toTeam);
    }

    public List<Team> findAllTeams() {
        return findAll().list().stream().map(EntityMapper::toTeam).toList();
    }

    @Transactional
    public Team updateTeam(UUID id, String displayName, int callCapPerHour) {
        TeamEntity entity = findById(id);
        entity.setDisplayName(displayName);
        entity.setCallCapPerHour(callCapPerHour);
        entity.setUpdatedAt(Instant.now());
        return EntityMapper.toTeam(entity);
    }

    @Transactional
    public TeamMember addMember(UUID teamId, TeamMember member) {
        TeamEntity team = findById(teamId);
        TeamMemberEntity me = new TeamMemberEntity(member.id(), team, member.name(), member.phone(), member.role().name());
        team.getMembers().add(me);
        getEntityManager().persist(me);
        return EntityMapper.toTeamMember(me);
    }

    @Transactional
    public void removeMember(UUID memberId) {
        getEntityManager()
                .createQuery("delete from TeamMemberEntity where id = :id")
                .setParameter("id", memberId)
                .executeUpdate();
    }

    @Transactional
    public void addOnCallEntry(UUID teamId, OnCallEntry entry) {
        TeamEntity team = findById(teamId);
        TeamMemberEntity member = getEntityManager().find(TeamMemberEntity.class, entry.member().id());
        OnCallEntryEntity oe = new OnCallEntryEntity(entry.id(), team, member, entry.validFrom(), entry.validUntil());
        team.getOnCallEntries().add(oe);
        getEntityManager().persist(oe);
    }

    @Transactional
    public void removeOnCallEntry(UUID entryId) {
        getEntityManager()
                .createQuery("delete from OnCallEntryEntity where id = :id")
                .setParameter("id", entryId)
                .executeUpdate();
    }

    public List<OnCallEntry> getOnCallEntries(UUID teamId) {
        return getEntityManager()
                .createQuery("from OnCallEntryEntity where team.id = :tid", OnCallEntryEntity.class)
                .setParameter("tid", teamId)
                .getResultList()
                .stream()
                .map(EntityMapper::toOnCallEntry)
                .toList();
    }
}
