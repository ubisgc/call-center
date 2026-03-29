package dk.sgc.callcenter.bootstrap;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Components;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeIn;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

@OpenAPIDefinition(
    info = @Info(title = "Call Center API", version = "0.1"),
    components = @Components(
        securitySchemes = {
            @SecurityScheme(
                securitySchemeName = "bearerAuth",
                type = SecuritySchemeType.HTTP,
                scheme = "bearer",
                description = "Admin API key — dev default: dev-admin-key"
            ),
            @SecurityScheme(
                securitySchemeName = "webhookSecret",
                type = SecuritySchemeType.APIKEY,
                apiKeyName = "X-Grafana-Webhook-Secret",
                in = SecuritySchemeIn.HEADER,
                description = "Grafana webhook shared secret — dev default: dev-secret"
            )
        }
    )
)
@ApplicationPath("/")
public class CallCenterApplication extends Application {
}
