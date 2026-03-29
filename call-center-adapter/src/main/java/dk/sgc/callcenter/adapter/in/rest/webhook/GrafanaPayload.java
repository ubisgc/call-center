package dk.sgc.callcenter.adapter.in.rest.webhook;

import org.eclipse.microprofile.openapi.annotations.media.Schema;
import java.util.List;
import java.util.Map;

@Schema(description = "Alertmanager webhook payload")
public record GrafanaPayload(
        @Schema(description = "Receiver name") String receiver,
        @Schema(description = "Overall status", enumeration = {"firing", "resolved"}) String status,
        @Schema(description = "Individual alerts") List<GrafanaAlert> alerts
) {
    @Schema(description = "Single alert from Alertmanager")
    public record GrafanaAlert(
            @Schema(description = "Alert status", enumeration = {"firing", "resolved"}) String status,
            @Schema(description = "Alert labels (must include alertname and team)") Map<String, String> labels,
            @Schema(description = "Alert annotations") Map<String, String> annotations,
            @Schema(description = "ISO-8601 alert start time") String startsAt,
            @Schema(description = "ISO-8601 alert end time") String endsAt,
            @Schema(description = "Alertmanager fingerprint — unique identifier for this alert label set", required = true) String fingerprint
    ) {}
}
