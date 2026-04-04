package dk.sgc.callcenter.adapter.in.rest.webhook;

import dk.sgc.callcenter.model.alert.Alert;
import dk.sgc.callcenter.model.alert.AlertFingerprint;
import dk.sgc.callcenter.model.alert.AlertStatus;

import java.time.Instant;
import java.util.Map;

public class GrafanaAlertMapper {

    private GrafanaAlertMapper() {}

    public static Alert toAlert(GrafanaPayload.GrafanaAlert grafanaAlert, String rawPayload) {
        String alertName = extractLabel(grafanaAlert.labels(), "alertname", "unknown");
        String team = extractLabel(grafanaAlert.labels(), "team", "unknown");
        String stf = extractLabel(grafanaAlert.labels(), "stf", "");
        String description = extractAnnotation(grafanaAlert.annotations(), "description");
        AlertStatus status = resolveStatus(grafanaAlert.status());
        AlertFingerprint fingerprint = AlertFingerprint.from(grafanaAlert.fingerprint());
        Instant startsAt = parseInstant(grafanaAlert.startsAt());

        return new Alert(fingerprint, alertName, team, stf, description, status, startsAt, Instant.now(), rawPayload);
    }

    private static Instant parseInstant(String value) {
        if (value == null || value.isBlank()) return Instant.now();
        try { return Instant.parse(value); } catch (Exception e) { return Instant.now(); }
    }

    private static String extractLabel(Map<String, String> labels, String key, String defaultValue) {
        if (labels == null) return defaultValue;
        return labels.getOrDefault(key, defaultValue);
    }

    private static String extractAnnotation(Map<String, String> annotations, String key) {
        if (annotations == null) return "";
        return annotations.getOrDefault(key, "");
    }

    private static AlertStatus resolveStatus(String status) {
        return "firing".equalsIgnoreCase(status) ? AlertStatus.FIRING : AlertStatus.RESOLVED;
    }
}
