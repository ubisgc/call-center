package dk.sgc.callcenter.model.alert;

import java.util.Objects;

public final class AlertFingerprint {

    private final String value;

    private AlertFingerprint(String value) {
        this.value = value;
    }

    public static AlertFingerprint from(String value) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("fingerprint must not be blank");
        return new AlertFingerprint(value);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof AlertFingerprint that)) return false;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    @Override
    public String toString() {
        return "AlertFingerprint[" + value + "]";
    }
}
