package dk.sgc.callcenter.bootstrap.model;

import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.alert.AlertStatus;
import dk.sgc.callcenter.model.suppression.SuppressionRule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuppressionRuleTest {

    private static final Instant NOW = Instant.parse("2026-01-15T12:00:00Z");
    private static final Instant ONE_HOUR_AGO = NOW.minusSeconds(3600);
    private static final Instant ONE_HOUR_LATER = NOW.plusSeconds(3600);

    @Test
    void matchesAlertWithinTimeBounds() {
        SuppressionRule rule = ruleWithPattern("payments", "DiskFull.*", null, ONE_HOUR_AGO, ONE_HOUR_LATER);
        Alert alert = alert("DiskFull-sda", "payments", "");

        assertTrue(rule.matches(alert, NOW));
    }

    @Test
    void doesNotMatchAlertBeforeValidFrom() {
        SuppressionRule rule = ruleWithPattern("payments", "DiskFull.*", null, ONE_HOUR_LATER, null);
        Alert alert = alert("DiskFull-sda", "payments", "");

        assertFalse(rule.matches(alert, NOW));
    }

    @Test
    void doesNotMatchAlertAfterValidUntil() {
        SuppressionRule rule = ruleWithPattern("payments", "DiskFull.*", null, ONE_HOUR_AGO, NOW.minusSeconds(1));
        Alert alert = alert("DiskFull-sda", "payments", "");

        assertFalse(rule.matches(alert, NOW));
    }

    @Test
    void matchesWithNullValidUntilIndefiniteSuppression() {
        SuppressionRule rule = ruleWithPattern("payments", ".*", null, ONE_HOUR_AGO, null);
        Alert alert = alert("AnyAlert", "payments", "");

        assertTrue(rule.matches(alert, NOW));
    }

    @Test
    void doesNotMatchWhenAlertNamePatternDoesNotMatch() {
        SuppressionRule rule = ruleWithPattern("payments", "DiskFull.*", null, ONE_HOUR_AGO, ONE_HOUR_LATER);
        Alert alert = alert("HighCPU", "payments", "");

        assertFalse(rule.matches(alert, NOW));
    }

    @Test
    void doesNotMatchWhenTeamNameDiffers() {
        SuppressionRule rule = ruleWithPattern("payments", "DiskFull.*", null, ONE_HOUR_AGO, ONE_HOUR_LATER);
        Alert alert = alert("DiskFull-sda", "orders", "");

        assertFalse(rule.matches(alert, NOW));
    }

    @Test
    void matchesStfPatternWhenProvided() {
        SuppressionRule rule = ruleWithPattern(null, ".*", "checkout.*", ONE_HOUR_AGO, ONE_HOUR_LATER);
        Alert alert = alert("HighCPU", "payments", "checkout-service");

        assertTrue(rule.matches(alert, NOW));
    }

    @Test
    void doesNotMatchWhenStfPatternDoesNotMatch() {
        SuppressionRule rule = ruleWithPattern(null, ".*", "checkout.*", ONE_HOUR_AGO, ONE_HOUR_LATER);
        Alert alert = alert("HighCPU", "payments", "billing-service");

        assertFalse(rule.matches(alert, NOW));
    }

    @Test
    void matchesAllTeamsWhenTeamNameIsNull() {
        SuppressionRule rule = ruleWithPattern(null, ".*", null, ONE_HOUR_AGO, ONE_HOUR_LATER);

        assertTrue(rule.matches(alert("AnyAlert", "payments", ""), NOW));
        assertTrue(rule.matches(alert("AnyAlert", "orders", ""), NOW));
    }

    private SuppressionRule ruleWithPattern(String team, String alertPattern, String stfPattern,
                                             Instant from, Instant until) {
        return new SuppressionRule(UUID.randomUUID(), team, alertPattern, stfPattern, "test", from, until);
    }

    private Alert alert(String alertName, String team, String stf) {
        return new Alert(
                AlertFingerprint.from("fp-" + alertName + "-" + team + "-" + stf),
                alertName,
                team,
                stf,
                "description",
                AlertStatus.FIRING,
                NOW,
                "{}"
        );
    }
}
