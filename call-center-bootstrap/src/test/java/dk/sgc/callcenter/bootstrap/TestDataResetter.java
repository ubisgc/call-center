package dk.sgc.callcenter.bootstrap;

import dk.sgc.callcenter.model.oncall.MemberRole;
import dk.sgc.callcenter.model.oncall.OnCallEntry;
import dk.sgc.callcenter.model.oncall.Team;
import dk.sgc.callcenter.model.oncall.TeamMember;
import dk.sgc.callcenter.application.port.out.TeamStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * CDI bean for JPA-aware test data reset.
 * Called from InMemoryStoreResetCallback before each test.
 */
@ApplicationScoped
public class TestDataResetter {

    @Inject
    EntityManager em;

    @Inject
    TeamStore teamStore;

    @Transactional
    public void resetAndReseed() {
        // Delete in FK-safe order (children before parents)
        em.createNativeQuery("DELETE FROM call_attempt").executeUpdate();
        em.createNativeQuery("DELETE FROM on_call_entry").executeUpdate();
        em.createNativeQuery("DELETE FROM incident").executeUpdate();
        em.createNativeQuery("DELETE FROM alert_event").executeUpdate();
        em.createNativeQuery("DELETE FROM team_member").executeUpdate();
        em.createNativeQuery("DELETE FROM suppression_rule").executeUpdate();
        em.createNativeQuery("DELETE FROM team").executeUpdate();
        em.flush();

        // Re-seed the standard 'payments' team used by most tests
        Team paymentsTeam = new Team(UUID.randomUUID(), "payments", "Payments Team", 5);
        TeamMember devMember = new TeamMember(UUID.randomUUID(), "Dev On-Call", "+45000000001", MemberRole.DEVELOPER);
        paymentsTeam.addMember(devMember);
        OnCallEntry devOnCall = new OnCallEntry(UUID.randomUUID(), devMember, Instant.EPOCH, null);
        paymentsTeam.addScheduleEntry(devOnCall);
        teamStore.save(paymentsTeam);
    }
}
