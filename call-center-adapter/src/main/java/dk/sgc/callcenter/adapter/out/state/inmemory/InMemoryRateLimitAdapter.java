package dk.sgc.callcenter.adapter.out.state.inmemory;

import dk.sgc.callcenter.application.port.out.RateLimitPort;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class InMemoryRateLimitAdapter implements RateLimitPort {

    private static final String GLOBAL_KEY = "__global__";

    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();

    @Override
    public boolean isWithinLimit(String teamName, int cap) {
        return getCount(hourlyKey(teamName)) < cap;
    }

    @Override
    public void increment(String teamName) {
        counters.computeIfAbsent(hourlyKey(teamName), k -> new AtomicInteger(0)).incrementAndGet();
    }

    @Override
    public boolean isGlobalWithinLimit(int globalCap) {
        return getCount(hourlyKey(GLOBAL_KEY)) < globalCap;
    }

    @Override
    public void incrementGlobal() {
        counters.computeIfAbsent(hourlyKey(GLOBAL_KEY), k -> new AtomicInteger(0)).incrementAndGet();
    }

    private int getCount(String key) {
        AtomicInteger counter = counters.get(key);
        return counter == null ? 0 : counter.get();
    }

    private String hourlyKey(String name) {
        long currentHour = Instant.now().getEpochSecond() / 3600;
        return name + ":" + currentHour;
    }
}
