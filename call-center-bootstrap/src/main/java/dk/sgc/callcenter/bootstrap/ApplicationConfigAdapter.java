package dk.sgc.callcenter.bootstrap;

import dk.sgc.callcenter.application.service.ApplicationConfig;

/**
 * Bridges Quarkus @ConfigMapping (AppConfig) to the framework-free ApplicationConfig interface
 * consumed by application services.
 */
public class ApplicationConfigAdapter implements ApplicationConfig {

    private final AppConfig appConfig;
    private final String fallbackTeamName;

    public ApplicationConfigAdapter(AppConfig appConfig, String fallbackTeamName) {
        this.appConfig = appConfig;
        this.fallbackTeamName = fallbackTeamName;
    }

    @Override
    public int maxRetries() {
        return appConfig.call().maxRetries();
    }

    @Override
    public int retryIntervalSeconds() {
        return appConfig.call().retryIntervalSeconds();
    }

    @Override
    public int callTimeoutSeconds() {
        return appConfig.call().timeoutSeconds();
    }

    @Override
    public int dedupWindowMinutes() {
        return appConfig.dedup().windowMinutes();
    }

    @Override
    public int globalCapPerHour() {
        return appConfig.ratelimit().globalCapPerHour();
    }

    @Override
    public int defaultTeamCapPerHour() {
        return appConfig.ratelimit().defaultTeamCapPerHour();
    }

    @Override
    public String fallbackTeamName() {
        return "none".equals(fallbackTeamName) ? null : fallbackTeamName;
    }

    @Override
    public String callbackBaseUrl() {
        return appConfig.server().baseUrl();
    }
}
