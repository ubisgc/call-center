package dk.sgc.callcenter.application.service;

/**
 * Framework-free configuration interface consumed by application services.
 * Bootstrap module provides an implementation backed by Quarkus @ConfigMapping.
 */
public interface ApplicationConfig {
    int maxRetries();
    int retryIntervalSeconds();
    int callTimeoutSeconds();
    int dedupWindowMinutes();
    int globalCapPerHour();
    int defaultTeamCapPerHour();
    String fallbackTeamName();
    String callbackBaseUrl();
}
