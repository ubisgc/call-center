package dk.sgc.callcenter.application.port.out;

public interface RateLimitPort {
    boolean isWithinLimit(String teamName, int cap);
    void increment(String teamName);
    boolean isGlobalWithinLimit(int globalCap);
    void incrementGlobal();
}
