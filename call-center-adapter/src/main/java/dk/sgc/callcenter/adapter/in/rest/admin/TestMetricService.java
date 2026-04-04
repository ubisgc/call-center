package dk.sgc.callcenter.adapter.in.rest.admin;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.jboss.logging.Logger;

@ApplicationScoped
public class TestMetricService {

    private static final Logger LOG = Logger.getLogger(TestMetricService.class);

    private final ConcurrentHashMap<String, AtomicInteger> gaugeValues = new ConcurrentHashMap<>();

    @Inject
    MeterRegistry registry;

    public void setValue(int value, Map<String, String> labels) {
        LOG.infof("setValue called with value=%d, labels=%s", value, labels);
        String key = labels.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(e -> e.getKey() + "=" + e.getValue())
            .collect(Collectors.joining(","));

        gaugeValues.computeIfAbsent(key, k -> {
            AtomicInteger v = new AtomicInteger(0);
            String[] tags = labels.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .flatMap(e -> Stream.of(e.getKey(), e.getValue()))
                .toArray(String[]::new);
            Gauge.builder("call_center_test_alarm", v, AtomicInteger::get)
                 .description("Test alarm: set to 1 to trigger alert, 0 to resolve")
                 .tags(tags)
                 .register(registry);
            return v;
        }).set(value);
    }
}
