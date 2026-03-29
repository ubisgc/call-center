package dk.sgc.callcenter.adapter.in.rest.callback;

import jakarta.enterprise.inject.Vetoed;
import jakarta.ws.rs.container.ContainerRequestContext;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.RestResponse;
import org.jboss.resteasy.reactive.server.ServerRequestFilter;

import java.util.Optional;

@Vetoed
public class TwilioCallbackValidator {

    private static final Logger log = Logger.getLogger(TwilioCallbackValidator.class);

    @ServerRequestFilter
    public Optional<RestResponse<Void>> validateTwilioSignature(ContainerRequestContext context) {
        String path = context.getUriInfo().getPath();
        if (!path.startsWith("/callback/twilio")) {
            return Optional.empty();
        }

        log.warn("Twilio signature validation skipped in v0.1 — add real validation in v0.3");
        return Optional.empty();
    }
}
