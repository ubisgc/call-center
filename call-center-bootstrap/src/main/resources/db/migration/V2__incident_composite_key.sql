-- Drop global fingerprint unique constraint (same fingerprint can appear across episodes).
ALTER TABLE incident DROP CONSTRAINT IF EXISTS incident_fingerprint_key;

-- Add started_at column (Alertmanager's startsAt — stable per firing episode).
ALTER TABLE incident ADD COLUMN started_at TIMESTAMPTZ;

-- Back-fill existing rows using opened_at as approximation.
UPDATE incident SET started_at = opened_at WHERE started_at IS NULL;

ALTER TABLE incident ALTER COLUMN started_at SET NOT NULL;

-- Composite unique: one incident per (fingerprint, episode start time).
ALTER TABLE incident ADD CONSTRAINT uq_incident_fingerprint_started_at
    UNIQUE (fingerprint, started_at);
