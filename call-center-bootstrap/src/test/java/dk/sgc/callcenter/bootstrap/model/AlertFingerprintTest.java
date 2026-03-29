package dk.sgc.callcenter.bootstrap.model;

import dk.sgc.callcenter.model.alert.AlertFingerprint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AlertFingerprintTest {

    @Test
    void fromStoresValueAsIs() {
        AlertFingerprint fp = AlertFingerprint.from("abc123def456");
        assertEquals("abc123def456", fp.value());
    }

    @Test
    void sameValueProducesEqualFingerprints() {
        AlertFingerprint first = AlertFingerprint.from("abc123");
        AlertFingerprint second = AlertFingerprint.from("abc123");
        assertEquals(first, second);
        assertEquals(first.value(), second.value());
    }

    @Test
    void differentValuesProduceDifferentFingerprints() {
        AlertFingerprint a = AlertFingerprint.from("fp-alert-a");
        AlertFingerprint b = AlertFingerprint.from("fp-alert-b");
        assertNotEquals(a, b);
    }

    @Test
    void blankValueThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> AlertFingerprint.from(""));
        assertThrows(IllegalArgumentException.class, () -> AlertFingerprint.from("   "));
    }

    @Test
    void nullValueThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> AlertFingerprint.from(null));
    }
}
