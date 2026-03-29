package dk.sgc.callcenter.model.suppression;

import dk.sgc.callcenter.model.alert.Alert;

import java.time.Instant;
import java.util.UUID;
import java.util.regex.Pattern;

public class SuppressionRule {

    private final UUID id;
    private final String teamName;
    private final String alertNamePattern;
    private final String stfPattern;
    private final String reason;
    private final Instant validFrom;
    private final Instant validUntil;

    public SuppressionRule(
            UUID id,
            String teamName,
            String alertNamePattern,
            String stfPattern,
            String reason,
            Instant validFrom,
            Instant validUntil
    ) {
        this.id = id;
        this.teamName = teamName;
        this.alertNamePattern = alertNamePattern;
        this.stfPattern = stfPattern;
        this.reason = reason;
        this.validFrom = validFrom;
        this.validUntil = validUntil;
    }

    public boolean matches(Alert alert, Instant at) {
        if (!isWithinTimeBounds(at)) return false;
        if (!patternMatches(alertNamePattern, alert.alertName())) return false;
        if (stfPattern != null && !patternMatches(stfPattern, alert.stf())) return false;
        if (teamName != null && !teamName.equals(alert.team())) return false;
        return true;
    }

    private boolean isWithinTimeBounds(Instant at) {
        boolean afterStart = !at.isBefore(validFrom);
        boolean beforeEnd = validUntil == null || at.isBefore(validUntil);
        return afterStart && beforeEnd;
    }

    private boolean patternMatches(String pattern, String value) {
        return Pattern.compile(pattern).matcher(value).matches();
    }

    public UUID id() { return id; }
    public String teamName() { return teamName; }
    public String alertNamePattern() { return alertNamePattern; }
    public String stfPattern() { return stfPattern; }
    public String reason() { return reason; }
    public Instant validFrom() { return validFrom; }
    public Instant validUntil() { return validUntil; }
}
