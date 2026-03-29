package dk.sgc.callcenter.bootstrap;

import io.quarkus.arc.Arc;
import io.quarkus.test.junit.callback.QuarkusTestBeforeEachCallback;
import io.quarkus.test.junit.callback.QuarkusTestMethodContext;

/**
 * Resets all stores before each test method to ensure test isolation.
 * Delegates to TestDataResetter which runs cleanup + re-seed in a single transaction.
 */
public class InMemoryStoreResetCallback implements QuarkusTestBeforeEachCallback {

    @Override
    public void beforeEach(QuarkusTestMethodContext context) {
        if (!Arc.container().isRunning()) {
            return;
        }
        Arc.container().select(TestDataResetter.class).get().resetAndReseed();
    }
}
