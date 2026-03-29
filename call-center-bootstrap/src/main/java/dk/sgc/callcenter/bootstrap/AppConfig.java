package dk.sgc.callcenter.bootstrap;

import io.smallrye.config.ConfigMapping;

@ConfigMapping(prefix = "callcenter")
public interface AppConfig {

    WebhookConfig webhook();
    CallConfig call();
    DedupConfig dedup();
    RateLimitConfig ratelimit();
    AdminConfig admin();
    ServerConfig server();

    interface WebhookConfig {
        String secret();
    }

    interface CallConfig {
        int maxRetries();
        int retryIntervalSeconds();
        int timeoutSeconds();
    }

    interface DedupConfig {
        int windowMinutes();
    }

    interface RateLimitConfig {
        int globalCapPerHour();
        int defaultTeamCapPerHour();
    }

    interface AdminConfig {
        String apiKey();
    }

    interface ServerConfig {
        String baseUrl();
    }

    @io.smallrye.config.WithDefault("none")
    String fallbackTeamName();

    @io.smallrye.config.WithDefault("false")
    boolean seedEnabled();
}
