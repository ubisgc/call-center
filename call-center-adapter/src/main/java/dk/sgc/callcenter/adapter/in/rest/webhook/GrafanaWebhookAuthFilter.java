package dk.sgc.callcenter.adapter.in.rest.webhook;

import jakarta.enterprise.inject.Vetoed;
import jakarta.ws.rs.container.ContainerRequestContext;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import java.security.MessageDigest;
import java.util.Optional;
import java.util.logging.Logger;

@Vetoed
public class GrafanaWebhookAuthFilter {

    private static final Logger log = Logger.getLogger(GrafanaWebhookAuthFilter.class.getName());
    private static final String SECRET_HEADER = "X-Grafana-Webhook-Secret";

    private final String expectedSecret;

    public GrafanaWebhookAuthFilter(String expectedSecret) {
        this.expectedSecret = expectedSecret;
    }

    @ServerRequestFilter
    public Optional<RestResponse<Void>> filterWebhookRequests(ContainerRequestContext context) {
        String path = context.getUriInfo().getPath();
        if (!path.startsWith("/webhook/grafana")) {
            return Optional.empty();
        }

        String providedSecret = context.getHeaderString(SECRET_HEADER);
        if (!isSecretValid(providedSecret)) {
            log.warning("Rejected webhook request: invalid or missing secret header");
            return Optional.of(RestResponse.status(RestResponse.Status.UNAUTHORIZED));
        }

        return Optional.empty();
    }

    private boolean isSecretValid(String providedSecret) {
        if (providedSecret == null || expectedSecret == null) {
            return false;
        }
        return MessageDigest.isEqual(
                providedSecret.getBytes(),
                expectedSecret.getBytes()
        );
    }
}
