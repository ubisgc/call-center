package dk.sgc.callcenter.adapter.in.rest.admin;

import jakarta.enterprise.inject.Vetoed;
import jakarta.ws.rs.container.ContainerRequestContext;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import java.security.MessageDigest;
import java.util.Optional;
import java.util.logging.Logger;

@Vetoed
public class AdminAuthFilter {

    private static final Logger log = Logger.getLogger(AdminAuthFilter.class.getName());
    private static final String BEARER_PREFIX = "Bearer ";

    private final String expectedApiKey;

    public AdminAuthFilter(String expectedApiKey) {
        this.expectedApiKey = expectedApiKey;
    }

    @ServerRequestFilter
    public Optional<RestResponse<Void>> filterAdminRequests(ContainerRequestContext context) {
        String path = context.getUriInfo().getPath();
        if (!path.startsWith("/admin/")) {
            return Optional.empty();
        }

        String authHeader = context.getHeaderString("Authorization");
        if (!isBearerTokenValid(authHeader)) {
            log.warning("Rejected admin request: invalid or missing Authorization header for path: " + path);
            return Optional.of(RestResponse.status(RestResponse.Status.UNAUTHORIZED));
        }

        return Optional.empty();
    }

    private boolean isBearerTokenValid(String authHeader) {
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            return false;
        }
        String providedKey = authHeader.substring(BEARER_PREFIX.length());
        return MessageDigest.isEqual(providedKey.getBytes(), expectedApiKey.getBytes());
    }
}
